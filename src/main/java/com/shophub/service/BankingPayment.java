package com.shophub.service;

/**
 * Thanh toán chuyển khoản ngân hàng.
 */
public class BankingPayment implements PaymentProcessor {

    private final String bankCode;

    public BankingPayment(String bankCode) {
        if (bankCode == null || bankCode.isBlank()) {
            throw new IllegalArgumentException("Mã ngân hàng không được để trống.");
        }
        this.bankCode = bankCode.trim().toUpperCase();
    }

    public String getBankCode() {
        return bankCode;
    }

    @Override
    public String getMethodName() {
        return "Chuyển khoản (" + bankCode + ")";
    }

    @Override
    public String pay(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0.");
        }
        return String.format("Thanh toán chuyển khoản %s thành công: %,d đ.", bankCode, amount);
    }
}
