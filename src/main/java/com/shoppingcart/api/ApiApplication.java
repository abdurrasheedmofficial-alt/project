package com.shoppingcart.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class that bootstrap the Spring Boot Shopping Cart application.
 * 
 * Annotations used:
 * - {@link SpringBootApplication}: Composes @Configuration, @EnableAutoConfiguration, and @ComponentScan.
 */
@SpringBootApplication
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
