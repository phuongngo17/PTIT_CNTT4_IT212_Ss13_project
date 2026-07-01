package com.technova.shop.service;

import com.technova.shop.dto.request.OrderRequest;
import com.technova.shop.dto.request.UpdateOrderStatusRequest;
import com.technova.shop.dto.response.OrderResponse;
import com.technova.shop.dto.response.PageResponse;

public interface OrderService {
    OrderResponse placeOrder(String userEmail, OrderRequest request);
    PageResponse<OrderResponse> getOrderHistory(String userEmail, int page, int size);
    OrderResponse getOrderById(Long id, String userEmail);
    PageResponse<OrderResponse> getAllOrders(String status, int page, int size);
    OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request);
}
