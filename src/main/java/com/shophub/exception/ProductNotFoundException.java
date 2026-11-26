package com.shophub.exception;

/**
 * Custom Unchecked Exception dùng khi không tìm thấy sản phẩm trong hệ thống ShopHub.
 * Kế thừa RuntimeException để phù hợp với cơ chế @RestControllerAdvice trong Spring Boot.
 */
public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(String message) {
        super(message);
        this.productId = null;
    }

    public ProductNotFoundException(Long productId) {
        super("Không tìm thấy sản phẩm với mã ID: " + productId);
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}
