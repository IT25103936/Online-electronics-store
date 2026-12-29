package com.sliit.ecommerce.strategy;

import com.sliit.ecommerce.Entitys.Order;
import com.sliit.ecommerce.Entitys.Payment;
import org.springframework.stereotype.Component;

/**
 * Default strategy for general payments (e.g., Credit Card).
 */
@Component
public class DefaultPaymentStrategy implements PaymentStrategy {

    @Override
    public String getMethodName() {
        return "default";
    }

    @Override
    public void processPayment(Payment payment, Order order) {
        payment.setStatus("COMPLETED");
        order.setStatus("PENDING");
    }
}
