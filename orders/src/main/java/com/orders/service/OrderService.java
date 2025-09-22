package com.orders.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.example.booking.event.BookingEvent;
import com.orders.client.InventoryServiceClient;
import com.orders.entity.Order;
import com.orders.repository.OrderRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderService {

private  OrderRepository orderRepository;
private  InventoryServiceClient inventoryServiceClient;
// private com.example.client.InventoryServiceClient inventoryServiceClient;
@Autowired
public OrderService(OrderRepository orderRepository,InventoryServiceClient inventoryServiceClient){
    this.orderRepository=orderRepository;
    this.inventoryServiceClient=inventoryServiceClient;
}

    @KafkaListener(topics ="booking",groupId = "order-service")
    public void orderEvent(BookingEvent bookingEvent){
        log.info("Received orderEvent:{}",bookingEvent);

        //create order object for db
            Order order=createOrder(bookingEvent);
            orderRepository.saveAndFlush(order);
        //update inventory
        inventoryServiceClient.updateInventory(order.getEventId(),order.getTicketCount());
          log.info("Inventory updated for event:{},less tickets:{}",order.getEventId(), order.getTicketCount());
    }

    private Order createOrder(BookingEvent bookingEvent){
        return Order.builder()
                .customerId(bookingEvent.getUserId())
                .eventId(bookingEvent.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build();
    }
}
