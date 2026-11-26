package com.shophub.model;

/**
 * Phân quyền người dùng trong hệ thống ShopHub.
 */
public enum Role {
    CUSTOMER("Khách hàng"),
    ADMIN("Quản trị viên");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }
}
