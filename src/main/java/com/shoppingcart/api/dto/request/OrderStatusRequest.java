package com.shoppingcart.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing a request to update Order status.
 */
@Getter
@Setter
public class OrderStatusRequest {

    @NotBlank(message = "Status cannot be blank")
    private String status;
}
