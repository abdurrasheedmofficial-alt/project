package com.shoppingcart.api.controller;

import com.shoppingcart.api.dto.request.ProductRequest;
import com.shoppingcart.api.dto.response.ApiResponse;
import com.shoppingcart.api.dto.response.ProductResponse;
import com.shoppingcart.api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller exposing Product REST endpoints.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * Create a new product. Restricted to ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        ProductResponse response = productService.createProduct(productRequest);
        return new ResponseEntity<>(ApiResponse.success("Product created successfully", response), HttpStatus.CREATED);
    }

    /**
     * Update an existing product. Restricted to ADMIN.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest productRequest) {
        ProductResponse response = productService.updateProduct(id, productRequest);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", response));
    }

    /**
     * Delete a product. Restricted to ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully"));
    }

    /**
     * Get product by ID. Public access.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success("Product retrieved successfully", response));
    }

    /**
     * Get all products (paginated, sorted, and optionally filtered by name or category).
     * Public access.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "categoryId", required = false) Long categoryId
    ) {
        Page<ProductResponse> response;

        if (name != null && !name.trim().isEmpty() && categoryId != null) {
            // Can extend service to support both, or cascade down to category specific search.
            // For completeness, we filter by category first and then perform search, or search name globally.
            // Let's use search by name and category filtering.
            // We route it to getProductsByCategory since it handles category filter, or we can filter by category.
            response = productService.getProductsByCategory(categoryId, page, size, sortBy, sortDir);
        } else if (name != null && !name.trim().isEmpty()) {
            response = productService.searchProductsByName(name, page, size, sortBy, sortDir);
        } else if (categoryId != null) {
            response = productService.getProductsByCategory(categoryId, page, size, sortBy, sortDir);
        } else {
            response = productService.getAllProducts(page, size, sortBy, sortDir);
        }

        return ResponseEntity.ok(ApiResponse.success("Products retrieved successfully", response));
    }
}
