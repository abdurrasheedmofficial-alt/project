package com.shoppingcart.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base abstract class for JPA entities that contains self-populating auditing fields.
 * 
 * Annotations:
 * - @MappedSuperclass: Designates a class whose mapping information is applied to the entities that inherit from it.
 * - @EntityListeners(AuditingEntityListener.class): Specifies that AuditingEntityListener should be used to capture auditing dates.
 * - @Getter / @Setter: Lombok annotations to automatically generate getters and setters.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
