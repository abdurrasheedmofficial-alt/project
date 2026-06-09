package com.shoppingcart.api.service;

import com.shoppingcart.api.dto.response.OrderResponse;

import java.util.List;

/**
 * Service interface for Order processing.
 */
public interface OrderService {

    OrderResponse placeOrder(Long userId);

    OrderResponse getOrderById(Long id, Long userId, String userRole);

    List<OrderResponse> getOrderHistory(Long userId);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long orderId, String status);
}
