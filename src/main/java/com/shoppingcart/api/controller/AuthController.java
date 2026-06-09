package com.shoppingcart.api.controller;

import com.shoppingcart.api.dto.request.LoginRequest;
import com.shoppingcart.api.dto.request.RegisterRequest;
import com.shoppingcart.api.dto.response.ApiResponse;
import com.shoppingcart.api.dto.response.AuthResponse;
import com.shoppingcart.api.dto.response.UserResponse;
import com.shoppingcart.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller to handle Authentication (login/signup) requests.
 * 
 * Annotations:
 * - @RestController: Combines @Controller and @ResponseBody.
 * - @RequestMapping: Configures path mapping for endpoints (/api/auth).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Endpoint for user login.
     * 
     * @param loginRequest Validated credentials body.
     * @return ResponseEntity enclosing ApiResponse with token details.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(ApiResponse.success("User authenticated successfully", response));
    }

    /**
     * Endpoint for user registration.
     * 
     * @param registerRequest Validated sign-up payload details.
     * @return ResponseEntity enclosing ApiResponse with user registration profile.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        UserResponse response = authService.registerUser(registerRequest);
        return new ResponseEntity<>(ApiResponse.success("User registered successfully", response), HttpStatus.CREATED);
    }
}
