package com.shophub.repository;

import com.shophub.entity.ProductImageEntity;
import com.shophub.entity.ProductImageId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImageEntity, ProductImageId> {
}
