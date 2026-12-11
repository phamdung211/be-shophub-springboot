package com.shophub.dto;

import com.shophub.model.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDto(Long id, String title, String description, BigDecimal price,
                         double discountPercentage, double rating, int stock, String brand,
                         String category, String thumbnail, String[] images, LocalDateTime createdAt) {
    public static ProductDto from(Product product) {
        return new ProductDto(product.getId(), product.getTitle(), product.getDescription(),
                product.getExactPrice(), product.getDiscountPercentage(), product.getRating(),
                product.getStock(), product.getBrand(), product.getCategory(),
                product.getThumbnail(), product.getImages(), product.getCreatedAt());
    }
}
