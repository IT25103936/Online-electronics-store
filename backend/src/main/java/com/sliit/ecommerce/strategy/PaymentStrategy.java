package com.sliit.ecommerce.strategy;

import com.sliit.ecommerce.Entitys.Order;
import com.sliit.ecommerce.Entitys.Payment;

/**
 * Strategy pattern interface for handling different payment methods.
 */
public interface PaymentStrategy {
    String getMethodName();
    void processPayment(Payment payment, Order order);
}
