package com.sliit.ecommerce.observer;

import com.sliit.ecommerce.Entitys.Order;
import org.springframework.stereotype.Component;


@Component
public class EmailOrderObserver implements OrderObserver {

    @Override
    public void update(Order order) {
        // In a real-world scenario, this would trigger an email using EmailService.
        // For demonstration of the Observer pattern, we log the notification.
        System.out.println("[Email Notification] Order #" + order.getOrderId() + " status has changed to: " + order.getStatus());
    }
}
