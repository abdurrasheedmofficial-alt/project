package com.shoppingcart.api.dto.response;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing authentication response containing JWT and user profile metadata.
 */
@Getter
@Setter
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String role;

    public AuthResponse(String token, Long id, String email, String role) {
        this.token = token;
        this.id = id;
        this.email = email;
        this.role = role;
    }
}
