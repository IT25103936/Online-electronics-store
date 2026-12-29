package com.sliit.ecommerce.observer;

import com.sliit.ecommerce.Entitys.Delivery;
import com.sliit.ecommerce.Entitys.Order;
import com.sliit.ecommerce.repository.DeliveryRepository;
import com.sliit.ecommerce.util.IdGenerator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Component
public class DeliveryOrderObserver implements OrderObserver {

    private final DeliveryRepository deliveryRepository;

    public DeliveryOrderObserver(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public void update(Order order) {
        if (order == null || order.getStatus() == null) return;
        
        String normalizedStatus = order.getStatus();
        
        Optional<Delivery> deliveryOpt = deliveryRepository.findByOrder_OrderId(order.getOrderId());
        Delivery delivery;
        
        if (deliveryOpt.isPresent()) {
            delivery = deliveryOpt.get();
        } else if ("In Transit".equals(normalizedStatus)
                || "Out for Delivery".equals(normalizedStatus)
                || "Delivered".equals(normalizedStatus)) {
            delivery = new Delivery();
            List<String> ids = new ArrayList<>();
            for (Delivery d : deliveryRepository.findAll()) {
                ids.add(d.getDeliveryId());
            }
            delivery.setDeliveryId(IdGenerator.nextId("DEL", ids));
            delivery.setOrder(order);
            delivery.setDeliveryDate(LocalDate.now().plusDays(3));
        } else {
            return;   // Status doesn't require a new delivery record
        }

        delivery.setStatus(normalizedStatus);
        deliveryRepository.save(delivery);
        
        System.out.println("[Delivery Sync] Synced delivery status to '" + normalizedStatus + "' for Order #" + order.getOrderId());
    }
}
