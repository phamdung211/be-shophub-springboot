package com.shophub.repository;

import com.shophub.entity.ProductReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductReviewRepository extends JpaRepository<ProductReviewEntity, Long> {
    List<ProductReviewEntity> findByProduct_IdOrderByCreatedAtDesc(Long productId);
}
