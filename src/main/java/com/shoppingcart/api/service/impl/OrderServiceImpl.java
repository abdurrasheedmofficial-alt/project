package com.shoppingcart.api.service.impl;

import com.shoppingcart.api.dto.response.OrderItemResponse;
import com.shoppingcart.api.dto.response.OrderResponse;
import com.shoppingcart.api.entity.*;
import com.shoppingcart.api.exception.BadRequestException;
import com.shoppingcart.api.exception.InsufficientStockException;
import com.shoppingcart.api.exception.ResourceNotFoundException;
import com.shoppingcart.api.repository.CartRepository;
import com.shoppingcart.api.repository.OrderRepository;
import com.shoppingcart.api.repository.ProductRepository;
import com.shoppingcart.api.repository.UserRepository;
import com.shoppingcart.api.service.CartService;
import com.shoppingcart.api.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing customer Orders.
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Shopping cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order. Shopping cart is empty");
        }

        // Create Order
        Order order = new Order(user, cart.getTotalAmount());

        // Validate stock, deduct stock, and convert CartItems to OrderItems
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            
            if (product.getStock() < cartItem.getQuantity()) {
                throw new InsufficientStockException(product.getName(), product.getStock(), cartItem.getQuantity());
            }

            // Deduct stock
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            // Create OrderItem
            OrderItem orderItem = new OrderItem(
                    order,
                    product,
                    cartItem.getQuantity(),
                    cartItem.getUnitPrice()
            );
            order.getItems().add(orderItem);
        }

        // Save order (will cascade and save order items)
        Order savedOrder = orderRepository.save(order);

        // Clear cart
        cartService.clearCartEntity(cart.getId());

        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id, Long userId, String userRole) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        // Enforce security boundaries: only ADMIN or the order owner can view the order details
        if (!userRole.equals("ROLE_ADMIN") && !order.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to view this order");
        }

        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrderHistory(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
        return orders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        try {
            OrderStatus newStatus = OrderStatus.valueOf(status.trim().toUpperCase());
            order.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status: " + status + ". Allowed values: PENDING, SHIPPED, DELIVERED, CANCELLED");
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToResponse(updatedOrder);
    }

    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getItems().stream().map(this::mapToItemResponse).collect(Collectors.toList()),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getOrderDate()
        );
    }

    private OrderItemResponse mapToItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPrice()
        );
    }
}
