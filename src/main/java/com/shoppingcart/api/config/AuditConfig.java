package com.shoppingcart.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class that enables Spring Data JPA Auditing capability in the application context.
 * 
 * Annotations:
 * - @Configuration: Registers this class as a source of bean definitions.
 * - @EnableJpaAuditing: Triggers the execution of auditing mechanisms in JPA entities.
 */
@Configuration
@EnableJpaAuditing
public class AuditConfig {
}
