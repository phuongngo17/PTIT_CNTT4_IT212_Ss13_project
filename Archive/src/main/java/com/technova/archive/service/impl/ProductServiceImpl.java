package com.technova.shop.service.impl;

import com.technova.shop.dto.request.ProductRequest;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.ProductResponse;
import com.technova.shop.entity.Category;
import com.technova.shop.entity.Product;
import com.technova.shop.exception.ResourceNotFoundException;
import com.technova.shop.repository.CategoryRepository;
import com.technova.shop.repository.ProductRepository;
import com.technova.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * ProductServiceImpl — handles product CRUD operations (FR-010).
 *
 * N+1 Prevention:
 *   All queries go through ProductRepository methods with JOIN FETCH / @EntityGraph.
 *   NO lazy loading is triggered inside this service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .brand(request.getBrand())
                .imageUrl(request.getImageUrl())
                .category(category)
                .isDeleted(false)
                .build();

        productRepository.save(product);
        log.info("Product created: {} (id={})", product.getName(), product.getId());
        return toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        // findByIdWithCategory uses JOIN FETCH — no N+1
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setBrand(request.getBrand());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        log.info("Product updated: id={}", id);
        return toResponse(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        // Soft delete — preserves order history integrity
        product.setIsDeleted(true);
        log.info("Product soft-deleted: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        // JOIN FETCH category in single query
        return productRepository.findByIdWithCategory(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAllProducts(int page, int size,
                                                        String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        // JOIN FETCH in repository — no N+1
        Page<ProductResponse> result = productRepository
                .findAllActiveWithCategory(pageable)
                .map(this::toResponse);
        return PageResponse.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String keyword, Long categoryId,
                                                         BigDecimal minPrice, BigDecimal maxPrice,
                                                         int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<ProductResponse> result = productRepository
                .searchProducts(keyword, categoryId, minPrice, maxPrice, pageable)
                .map(this::toResponse);
        return PageResponse.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAllProductsAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ProductResponse> result = productRepository
                .findAllWithCategoryAdmin(pageable)
                .map(this::toResponse);
        return PageResponse.of(result);
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .brand(product.getBrand())
                .inStock(product.getStockQuantity() > 0)
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
