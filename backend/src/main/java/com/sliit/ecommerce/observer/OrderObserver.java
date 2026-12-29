package com.sliit.ecommerce.observer;

import com.sliit.ecommerce.Entitys.Order;

/**
 * Observer interface for the Observer Design Pattern.
 * Classes implementing this interface will be notified when an Order's state changes.
 */
public interface OrderObserver {
    void update(Order order);
}
