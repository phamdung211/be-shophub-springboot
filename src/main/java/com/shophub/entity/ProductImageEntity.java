package com.shophub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "product_images", schema = "dbo")
public class ProductImageEntity {
    @EmbeddedId
    private ProductImageId id;

    @MapsId("productId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @Nationalized
    @Column(name = "image_url", length = 2048, nullable = false)
    private String imageUrl;

    protected ProductImageEntity() {
    }

    public ProductImageEntity(ProductEntity product, int sortOrder, String imageUrl) {
        this.id = new ProductImageId(product.getId(), sortOrder);
        this.product = product;
        this.imageUrl = imageUrl;
    }

    public ProductImageId getId() {
        return id;
    }

    public ProductEntity getProduct() {
        return product;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
