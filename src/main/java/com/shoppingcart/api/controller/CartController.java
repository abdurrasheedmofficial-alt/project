package com.shoppingcart.api.controller;

import com.shoppingcart.api.dto.request.CartItemRequest;
import com.shoppingcart.api.dto.response.ApiResponse;
import com.shoppingcart.api.dto.response.CartResponse;
import com.shoppingcart.api.security.UserDetailsImpl;
import com.shoppingcart.api.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controller exposing Cart management endpoints.
 * All paths are secured, ensuring users can only interact with their own cart.
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * Add a product to the authenticated user's cart.
     */
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addProductToCart(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody CartItemRequest cartItemRequest
    ) {
        CartResponse response = cartService.addProductToCart(userDetails.getId(), cartItemRequest);
        return ResponseEntity.ok(ApiResponse.success("Product added to cart successfully", response));
    }

    /**
     * Update the quantity of a product in the authenticated user's cart.
     */
    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateProductQuantity(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long productId,
            @RequestParam("quantity") int quantity
    ) {
        CartResponse response = cartService.updateProductQuantity(userDetails.getId(), productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Cart item quantity updated successfully", response));
    }

    /**
     * Remove a product from the authenticated user's cart.
     */
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeProductFromCart(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long productId
    ) {
        CartResponse response = cartService.removeProductFromCart(userDetails.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Product removed from cart successfully", response));
    }

    /**
     * View the authenticated user's cart.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> viewCart(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        CartResponse response = cartService.viewCart(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart retrieved successfully", response));
    }

    /**
     * Clear all items in the authenticated user's cart.
     */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        cartService.clearCart(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared successfully"));
    }
}
