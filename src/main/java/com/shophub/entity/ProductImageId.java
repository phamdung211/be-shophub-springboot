package com.shophub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ProductImageId(
        @Column(name = "product_id") Long productId,
        @Column(name = "sort_order") Integer sortOrder) implements Serializable {
}
