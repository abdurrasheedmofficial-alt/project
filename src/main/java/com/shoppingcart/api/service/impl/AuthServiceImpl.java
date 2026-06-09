package com.shoppingcart.api.service.impl;

import com.shoppingcart.api.dto.request.LoginRequest;
import com.shoppingcart.api.dto.request.RegisterRequest;
import com.shoppingcart.api.dto.response.AuthResponse;
import com.shoppingcart.api.dto.response.UserResponse;
import com.shoppingcart.api.entity.Role;
import com.shoppingcart.api.entity.User;
import com.shoppingcart.api.exception.BadRequestException;
import com.shoppingcart.api.repository.UserRepository;
import com.shoppingcart.api.security.JwtUtils;
import com.shoppingcart.api.security.UserDetailsImpl;
import com.shoppingcart.api.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for managing authentication and registration processes.
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    @Transactional
    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        return new AuthResponse(jwt, userDetails.getId(), userDetails.getUsername(), role);
    }

    @Override
    @Transactional
    public UserResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email is already in use!");
        }

        // Determine Role
        Role role = Role.ROLE_USER;
        if (registerRequest.getRole() != null) {
            String roleStr = registerRequest.getRole().trim().toUpperCase();
            if (roleStr.equals("ADMIN")) {
                role = Role.ROLE_ADMIN;
            } else if (roleStr.equals("USER")) {
                role = Role.ROLE_USER;
            } else {
                try {
                    role = Role.valueOf("ROLE_" + roleStr);
                } catch (IllegalArgumentException e) {
                    throw new BadRequestException("Invalid role provided: " + registerRequest.getRole());
                }
            }
        }

        User user = new User(
                registerRequest.getEmail(),
                passwordEncoder.encode(registerRequest.getPassword()),
                role
        );

        User savedUser = userRepository.save(user);

        return new UserResponse(savedUser.getId(), savedUser.getEmail(), savedUser.getRole().name());
    }
}
