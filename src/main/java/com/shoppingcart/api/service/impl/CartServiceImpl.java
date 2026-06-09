package com.shoppingcart.api.service.impl;

import com.shoppingcart.api.dto.request.CartItemRequest;
import com.shoppingcart.api.dto.response.CartItemResponse;
import com.shoppingcart.api.dto.response.CartResponse;
import com.shoppingcart.api.entity.Cart;
import com.shoppingcart.api.entity.CartItem;
import com.shoppingcart.api.entity.Product;
import com.shoppingcart.api.entity.User;
import com.shoppingcart.api.exception.InsufficientStockException;
import com.shoppingcart.api.exception.ResourceNotFoundException;
import com.shoppingcart.api.repository.CartItemRepository;
import com.shoppingcart.api.repository.CartRepository;
import com.shoppingcart.api.repository.ProductRepository;
import com.shoppingcart.api.repository.UserRepository;
import com.shoppingcart.api.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing Shopping Cart activities.
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    private Cart getOrCreateCartEntity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    @Override
    @Transactional
    public CartResponse addProductToCart(Long userId, CartItemRequest cartItemRequest) {
        Cart cart = getOrCreateCartEntity(userId);
        Product product = productRepository.findById(cartItemRequest.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", cartItemRequest.getProductId()));

        int requestedQuantity = cartItemRequest.getQuantity();
        if (product.getStock() < requestedQuantity) {
            throw new InsufficientStockException(product.getName(), product.getStock(), requestedQuantity);
        }

        Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getQuantity() + requestedQuantity;
            if (product.getStock() < newQuantity) {
                throw new InsufficientStockException(product.getName(), product.getStock(), newQuantity);
            }
            existingItem.setQuantity(newQuantity);
            existingItem.updateTotalPrice();
            cartItemRepository.save(existingItem);
        } else {
            CartItem cartItem = new CartItem(cart, product, requestedQuantity);
            cart.getItems().add(cartItem);
            cartItemRepository.save(cartItem);
        }

        cart.calculateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse removeProductFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCartEntity(userId);
        
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem with Product ID " + productId + " not found in user's cart"));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        cart.calculateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse updateProductQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getOrCreateCartEntity(userId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(product.getName(), product.getStock(), quantity);
        }

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem with Product ID " + productId + " not found in user's cart"));

        cartItem.setQuantity(quantity);
        cartItem.updateTotalPrice();
        cartItemRepository.save(cartItem);

        cart.calculateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse viewCart(Long userId) {
        Cart cart = getOrCreateCartEntity(userId);
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCartEntity(userId);
        clearCartEntityInternal(cart);
    }

    @Override
    @Transactional
    public void clearCartEntity(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "id", cartId));
        clearCartEntityInternal(cart);
    }

    private void clearCartEntityInternal(Cart cart) {
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }

    private CartResponse mapToResponse(Cart cart) {
        return new CartResponse(
                cart.getId(),
                cart.getUser().getId(),
                cart.getItems().stream().map(this::mapToItemResponse).collect(Collectors.toList()),
                cart.getTotalAmount()
        );
    }

    private CartItemResponse mapToItemResponse(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice()
        );
    }
}
