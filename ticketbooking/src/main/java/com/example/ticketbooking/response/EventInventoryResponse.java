package com.example.ticketbooking.response;



import java.math.BigDecimal;

import com.example.ticketbooking.entity.Venue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventInventoryResponse {
//it return this information to the user form database
    private Long eventId;
    private String events;
    private Long capacity;
    private Venue venue;
    private  BigDecimal ticketprice;
} 
