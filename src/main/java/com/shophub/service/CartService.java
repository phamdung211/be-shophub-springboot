package com.shophub.service;

import com.shophub.model.CartItem;
import com.shophub.model.OrderStatus;
import com.shophub.model.Product;
import com.shophub.model.User;

/**
 * Tầng nghiệp vụ xử lý giỏ hàng và thanh toán cho ShopHub.
 */
public class CartService {

    public static final double DEFAULT_VAT_RATE = 0.08;

    public long calculateSubtotal(CartItem[] items) {
        if (items == null || items.length == 0) {
            return 0L;
        }
        long subtotal = 0L;
        for (CartItem item : items) {
            if (item != null) {
                subtotal += item.getSubtotal();
            }
        }
        return subtotal;
    }

    public long calculateTotalWithVat(CartItem[] items, double vatRate) {
        if (vatRate < 0) {
            throw new IllegalArgumentException("Thuế VAT không được âm.");
        }
        long subtotal = calculateSubtotal(items);
        return Math.round(subtotal * (1.0 + vatRate));
    }

    /**
     * Xác nhận đặt hàng: kiểm tra tồn kho, trừ kho, xử lý thanh toán đa hình và trả về biên nhận.
     */
    public String checkout(User customer, CartItem[] items, double vatRate, PaymentProcessor paymentProcessor) {
        if (customer == null) {
            throw new IllegalArgumentException("Thông tin khách hàng không được null.");
        }
        if (items == null || items.length == 0) {
            throw new IllegalArgumentException("Giỏ hàng đang trống.");
        }
        if (paymentProcessor == null) {
            throw new IllegalArgumentException("Phương thức thanh toán không được null.");
        }

        // Kiểm tra tồn kho toàn bộ giỏ hàng trước khi trừ để tránh trừ dở dang khi có lỗi
        for (CartItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Phần tử trong giỏ hàng không được null.");
            }
            Product product = item.getProduct();
            if (item.getQuantity() > product.getStock()) {
                throw new IllegalStateException(
                        "Sản phẩm '" + product.getTitle() + "' chỉ còn " + product.getStock() + " sản phẩm.");
            }
        }

        for (CartItem item : items) {
            item.getProduct().decreaseStock(item.getQuantity());
        }

        long total = calculateTotalWithVat(items, vatRate);
        String paymentReceipt = paymentProcessor.pay(total);
        OrderStatus initialStatus = OrderStatus.PENDING;

        return String.format(
                "Đơn hàng của %s | Trạng thái: %s (%s) | Phương thức: %s | %s",
                customer.getFullName(),
                initialStatus,
                initialStatus.getDisplayName(),
                paymentProcessor.getMethodName(),
                paymentReceipt);
    }
}
