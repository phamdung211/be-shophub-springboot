package com.shophub.model;

import java.time.LocalDateTime;

/**
 * Lớp cha trừu tượng cho các thực thể trong hệ thống ShopHub.
 * Chứa các thuộc tính định danh chung (id, createdAt) để tránh lặp code ở Product, User,...
 */
public abstract class BaseEntity {

    private Long id;
    private LocalDateTime createdAt;

    protected BaseEntity() {
        this.createdAt = LocalDateTime.now();
    }

    protected BaseEntity(Long id) {
        this();
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException("Thời gian tạo không được để trống.");
        }
        this.createdAt = createdAt;
    }

    /**
     * Hợp đồng trừu tượng buộc mọi thực thể con phải tự mô tả bản thân (Polymorphism).
     *
     * @return Chuỗi tóm tắt thông tin thực thể
     */
    public abstract String getSummary();
}
