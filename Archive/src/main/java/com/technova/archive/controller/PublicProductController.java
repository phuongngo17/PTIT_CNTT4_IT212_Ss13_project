package com.technova.shop.controller;

import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.ProductResponse;
import com.technova.shop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * PublicProductController — unauthenticated product browsing.
 *
 * GET /api/v1/public/products          → FR-004 (list + paginate)
 * GET /api/v1/public/products/{id}     → FR-004 (product detail)
 * GET /api/v1/public/products/search   → FR-005 (search + filter)
 *
 * All endpoints: PUBLIC — no authentication required (BR: Guests can browse).
 */
@RestController
@RequestMapping("/api/v1/public/products")
@RequiredArgsConstructor
@Tag(name = "Public Products", description = "Browse and search products (no auth required)")
public class PublicProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Get all products (paginated)")
    public ResponseEntity<PageResponse<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(
                productService.getAllProducts(page, size, sortBy, direction));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product detail by ID")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search products with filters")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "price") String sortBy) {
        return ResponseEntity.ok(
                productService.searchProducts(q, categoryId, minPrice, maxPrice, page, size, sortBy));
    }
}
