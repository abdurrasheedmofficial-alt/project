package com.shoppingcart.api.service;

import com.shoppingcart.api.dto.request.ProductRequest;
import com.shoppingcart.api.dto.response.ProductResponse;
import org.springframework.data.domain.Page;

/**
 * Service interface for Product catalog operations.
 */
public interface ProductService {

    ProductResponse createProduct(ProductRequest productRequest);

    ProductResponse updateProduct(Long id, ProductRequest productRequest);

    void deleteProduct(Long id);

    ProductResponse getProductById(Long id);

    Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> searchProductsByName(String name, int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> getProductsByCategory(Long categoryId, int page, int size, String sortBy, String sortDir);
}
