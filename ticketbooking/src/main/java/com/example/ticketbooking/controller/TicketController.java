package com.example.ticketbooking.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.ticketbooking.entity.Event;
import com.example.ticketbooking.entity.Venue;
import com.example.ticketbooking.response.EventInventoryResponse;
import com.example.ticketbooking.service.InventoryService;
import com.example.ticketbooking.response.VenueInventoryResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class TicketController {

    private  InventoryService inventoryService;

      @Autowired
      public TicketController(final InventoryService inventoryService){
        this.inventoryService=inventoryService;
      }

          @GetMapping("/ticket/events")
          public @ResponseBody List<EventInventoryResponse> inventoryGetAllEvents(){
            return inventoryService.getAllEvents();
          }


          @GetMapping("/ticket/venue/{venueId}")
          public @ResponseBody VenueInventoryResponse inventoryByVenueId(@PathVariable("venueId")Long venueId){
            return inventoryService.getVenueInformation(venueId);
          }

           @GetMapping("/ticket/events/{eventId}")
          public @ResponseBody EventInventoryResponse inventoryForEVent(@PathVariable("eventId")Long eventId){
            return inventoryService.getEventInventory(eventId);
          }

          @PutMapping("/ticket/events/{eventId}/capacity/{capacity}")
          public ResponseEntity<Void> updateEventCapacity(@PathVariable("eventId") Long eventId,
                                                          @PathVariable("capacity") Long ticketsBooked)
                {
                       inventoryService.updateEventCapacity(eventId,ticketsBooked);
                        return ResponseEntity.ok().build();
                }
}


