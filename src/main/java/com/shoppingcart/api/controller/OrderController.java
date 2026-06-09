package com.shoppingcart.api.controller;

import com.shoppingcart.api.dto.request.OrderStatusRequest;
import com.shoppingcart.api.dto.response.ApiResponse;
import com.shoppingcart.api.dto.response.OrderResponse;
import com.shoppingcart.api.security.UserDetailsImpl;
import com.shoppingcart.api.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller exposing Order management endpoints.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Place an order from the user's current shopping cart.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        OrderResponse response = orderService.placeOrder(userDetails.getId());
        return new ResponseEntity<>(ApiResponse.success("Order placed successfully", response), HttpStatus.CREATED);
    }

    /**
     * Get order details by ID. Restricted to the order owner or ADMIN.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails
    ) {
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        OrderResponse response = orderService.getOrderById(id, userDetails.getId(), role);
        return ResponseEntity.ok(ApiResponse.success("Order details retrieved successfully", response));
    }

    /**
     * Get purchase history for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrderHistory(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<OrderResponse> response = orderService.getOrderHistory(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Order history retrieved successfully", response));
    }

    /**
     * Get all placed orders. Restricted to ADMIN.
     */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        List<OrderResponse> response = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.success("All orders retrieved successfully", response));
    }

    /**
     * Update order status. Restricted to ADMIN.
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest statusRequest
    ) {
        OrderResponse response = orderService.updateOrderStatus(id, statusRequest.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Order status updated successfully", response));
    }
}
