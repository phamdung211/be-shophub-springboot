package com.shophub.service;

/**
 * Thanh toán tiền mặt khi nhận hàng (COD).
 */
public class CodPayment implements PaymentProcessor {

    @Override
    public String getMethodName() {
        return "COD (Thanh toán khi nhận hàng)";
    }

    @Override
    public String pay(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0.");
        }
        return String.format("Tạo phiếu thu COD thành công: %,d đ (thu khi giao).", amount);
    }
}
