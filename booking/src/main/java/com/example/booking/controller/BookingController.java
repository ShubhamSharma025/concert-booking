package com.example.booking.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.booking.service.BookingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.booking.request.BookingRequest;
import com.example.booking.response.BookingResponse;  

@RestController
@RequestMapping("/api/v1")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService){
        this.bookingService=bookingService;
    }

     @PostMapping(consumes="application/json",produces = "application/json",path="/booking")
     public BookingResponse createBooking(@RequestBody BookingRequest request){
            return bookingService.createBooking(request);
     }

}
