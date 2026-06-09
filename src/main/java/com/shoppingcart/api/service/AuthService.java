package com.shoppingcart.api.service;

import com.shoppingcart.api.dto.request.LoginRequest;
import com.shoppingcart.api.dto.request.RegisterRequest;
import com.shoppingcart.api.dto.response.AuthResponse;
import com.shoppingcart.api.dto.response.UserResponse;

/**
 * Service interface for Authentication operations.
 */
public interface AuthService {

    AuthResponse authenticateUser(LoginRequest loginRequest);

    UserResponse registerUser(RegisterRequest registerRequest);
}
