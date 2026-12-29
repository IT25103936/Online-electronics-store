package com.sliit.ecommerce.strategy;

import com.sliit.ecommerce.Entitys.Order;
import com.sliit.ecommerce.Entitys.Payment;
import org.springframework.stereotype.Component;

/**
 * Strategy for Cash on Delivery (COD) payments.
 */
@Component
public class CodPaymentStrategy implements PaymentStrategy {

    @Override
    public String getMethodName() {
        return "cod";
    }

    @Override
    public void processPayment(Payment payment, Order order) {
        payment.setStatus("PENDING");
        order.setStatus("PENDING");
    }
}
