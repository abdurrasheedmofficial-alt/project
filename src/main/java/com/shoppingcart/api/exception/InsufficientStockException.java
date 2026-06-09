package com.shoppingcart.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception thrown when a checkout or cart update action exceeds the available stock of a product.
 * Returns 400 Bad Request status.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String productName, int availableStock, int requestedQuantity) {
        super(String.format("Insufficient stock for product '%s'. Available: %d, Requested: %d", 
                productName, availableStock, requestedQuantity));
    }
}
