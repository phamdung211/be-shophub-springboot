package com.shophub.service;

/**
 * Thanh toán chuyển khoản ngân hàng.
 */
public class BankingPayment implements PaymentProcessor {

    private final String bankCode;
    private String accountNumber;

    public BankingPayment(String bankCode) {
        if (bankCode == null || bankCode.isBlank()) {
            throw new IllegalArgumentException("Mã ngân hàng không được để trống.");
        }
        this.bankCode = bankCode.trim().toUpperCase();
        this.accountNumber = "";
    }

    public BankingPayment(String accountNumber, String bankCode) {
        this(bankCode);
        this.accountNumber = accountNumber != null ? accountNumber.trim() : "";
    }

    public String getAccountNumber() {
        return accountNumber;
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
