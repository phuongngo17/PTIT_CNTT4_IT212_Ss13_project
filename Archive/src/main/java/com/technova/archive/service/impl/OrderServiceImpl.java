package com.technova.shop.service.impl;

import com.technova.shop.dto.request.OrderRequest;
import com.technova.shop.dto.request.UpdateOrderStatusRequest;
import com.technova.shop.dto.response.OrderResponse;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.entity.*;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.ResourceNotFoundException;
import com.technova.shop.repository.OrderRepository;
import com.technova.shop.repository.ProductRepository;
import com.technova.shop.repository.UserRepository;
import com.technova.shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderServiceImpl — handles checkout and order management (FR-007, FR-008).
 *
 * Transaction Safety (UC-005):
 *   The placeOrder() method is @Transactional:
 *     - All inventory deductions are atomic with order creation.
 *     - If ANY step fails → full rollback (cart not cleared, inventory not deducted).
 *
 * N+1 Prevention:
 *   - getOrderHistory: delegates to findByUserWithItems (JOIN FETCH items+products)
 *   - getOrderById: delegates to findByIdWithItems (JOIN FETCH)
 *   - getAllOrders: delegates to findAllWithUserAndItems (JOIN FETCH)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Place an order — atomic transaction.
     * UC-005 Main Flow implementation.
     */
    @Override
    @Transactional
    public OrderResponse placeOrder(String userEmail, OrderRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Step 1: Validate stock for all items before touching inventory
        List<Product> products = new ArrayList<>();
        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findByIdWithCategory(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemReq.getProductId()));

            if (product.getIsDeleted()) {
                throw new BusinessException("Product is no longer available: " + product.getName());
            }
            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new BusinessException(
                        "Insufficient stock for product: " + product.getName()
                        + " (available: " + product.getStockQuantity()
                        + ", requested: " + itemReq.getQuantity() + ")");
            }
            products.add(product);
        }

        // Step 2: Create Order
        Order order = Order.builder()
                .user(user)
                .shippingAddress(request.getShippingAddress())
                .paymentMethod(request.getPaymentMethod())
                .note(request.getNote())
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(BigDecimal.ZERO)
                .build();

        // Step 3: Create OrderItems + deduct inventory (atomic in same transaction)
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < request.getItems().size(); i++) {
            OrderRequest.OrderItemRequest itemReq = request.getItems().get(i);
            Product product = products.get(i);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .productNameSnapshot(product.getName())  // snapshot
                    .build();

            order.addItem(orderItem);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));

            // Deduct inventory — atomic with order creation
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
        }

        order.setTotalAmount(total);
        orderRepository.save(order);

        log.info("Order placed: id={}, user={}, total={}", order.getId(), userEmail, total);
        return toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getOrderHistory(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        // JOIN FETCH items+products in one query — no N+1
        Page<OrderResponse> result = orderRepository
                .findByUserWithItems(user.getId(), PageRequest.of(page, size))
                .map(this::toResponse);
        return PageResponse.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id, String userEmail) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        // Security: customer can only see own orders
        if (!order.getUser().getEmail().equals(userEmail)) {
            throw new BusinessException("Access denied: order does not belong to you");
        }
        return toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(String status, int page, int size) {
        OrderStatus orderStatus = status != null ? OrderStatus.valueOf(status) : null;
        Page<OrderResponse> result = orderRepository
                .findAllWithUserAndItems(orderStatus,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::toResponse);
        return PageResponse.of(result);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        order.setStatus(request.getStatus());
        log.info("Order {} status updated to {}", id, request.getStatus());
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProductNameSnapshot())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .paymentMethod(order.getPaymentMethod())
                .note(order.getNote())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .customerEmail(order.getUser().getEmail())
                .items(itemResponses)
                .build();
    }
}
