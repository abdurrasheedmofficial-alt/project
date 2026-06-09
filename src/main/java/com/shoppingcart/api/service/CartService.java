package com.shoppingcart.api.service;

import com.shoppingcart.api.dto.request.CartItemRequest;
import com.shoppingcart.api.dto.response.CartResponse;

/**
 * Service interface for Shopping Cart operations.
 */
public interface CartService {

    CartResponse addProductToCart(Long userId, CartItemRequest cartItemRequest);

    CartResponse removeProductFromCart(Long userId, Long productId);

    CartResponse updateProductQuantity(Long userId, Long productId, int quantity);

    CartResponse viewCart(Long userId);

    void clearCart(Long userId);
    
    void clearCartEntity(Long cartId); // Helper for checkout
}
