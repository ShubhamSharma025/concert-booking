package com.example.booking.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.data.repository.config.CustomRepositoryImplementationDetector;
import org.springframework.stereotype.Service;

import com.example.booking.client.InventoryServiceClient;
import com.example.booking.entity.Customer;
import com.example.booking.event.BookingEvent;
import com.example.booking.repository.CustomerRepository;
import com.example.booking.request.BookingRequest;
import com.example.booking.response.BookingResponse;
import com.example.booking.response.InventoryResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j

public class BookingService {
            private final CustomerRepository customerRepository;
            private final InventoryServiceClient inventoryServiceClient;
            private final KafkaTemplate<String,BookingEvent> kafkaTemplate;

            @Autowired
            public BookingService(final CustomerRepository customerRepository,
                                final InventoryServiceClient inventoryServiceClient,
                                 final KafkaTemplate<String, BookingEvent> kafkaTemplate)  {
                this.customerRepository=customerRepository;
                this.inventoryServiceClient=inventoryServiceClient;
                this.kafkaTemplate=kafkaTemplate;
            }


            public BookingResponse createBooking(final BookingRequest request)
        {
                //check if user exists
              final Customer customer= customerRepository.findById(request.getUserId()).orElse(null);
                if(customer==null){
                    throw new RuntimeException("User Not found");
                }                   
                //check if there is enough inventory 

                final InventoryResponse inventoryResponse=inventoryServiceClient.getInventory(request.getEventId());
                log.info("Inventory  service response: {} ",inventoryResponse);
                 if(inventoryResponse.getCapacity()<request.getTicketCount()){
                    throw new RuntimeException("Not enough tickets");
                 }
                //get event information to also get cenue information
                //create booking 
                 final BookingEvent bookingEvent=createBookingEvent(request,customer,inventoryResponse);
                    kafkaTemplate.send("booking",bookingEvent);

                    log.info("booking sent to kafka:{}",bookingEvent);
                    return BookingResponse.builder()
                            .userId(customer.getId())
                            .eventId(request.getEventId())
                            .ticketCount(request.getTicketCount())
                            .totalPrice(inventoryResponse.getTicketprice().multiply(BigDecimal.valueOf(request.getTicketCount())))
                            .build();
                //send booking to order service on kafka topic


         //   return BookingResponse.builder().build();

        }

        private BookingEvent createBookingEvent(final BookingRequest request,
                                              final Customer customer,
                                              final InventoryResponse inventoryResponse) {
            return BookingEvent.builder()
                    .userId(customer.getId())
                    .eventId(request.getEventId())
                    .ticketCount(request.getTicketCount())
                    .totalPrice(inventoryResponse.getTicketprice().multiply(BigDecimal.valueOf(request.getTicketCount())))
                    .build();
        }                                                                   
    }
