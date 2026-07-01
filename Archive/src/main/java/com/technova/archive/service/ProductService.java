package com.technova.shop.service;

import com.technova.shop.dto.request.ProductRequest;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.ProductResponse;

import java.math.BigDecimal;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
    ProductResponse getProductById(Long id);
    PageResponse<ProductResponse> getAllProducts(int page, int size, String sortBy, String direction);
    PageResponse<ProductResponse> searchProducts(String keyword, Long categoryId,
                                                  BigDecimal minPrice, BigDecimal maxPrice,
                                                  int page, int size, String sortBy);
    PageResponse<ProductResponse> getAllProductsAdmin(int page, int size);
}
