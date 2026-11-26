package com.shophub.service;

/**
 * Interface trừu tượng hóa cổng thanh toán (Abstraction & Runtime Polymorphism).
 */
public interface PaymentProcessor {

    String getMethodName();

    String pay(long amount);
}
