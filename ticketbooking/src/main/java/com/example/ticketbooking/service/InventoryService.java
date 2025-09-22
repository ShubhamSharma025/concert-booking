package com.example.ticketbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.ticketbooking.response.EventInventoryResponse;
import com.example.ticketbooking.response.VenueInventoryResponse;
import com.example.ticketbooking.entity.Event;
import com.example.ticketbooking.repository.EventRepository;
import com.example.ticketbooking.repository.VenueRepository;
import com.example.ticketbooking.entity.Venue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InventoryService {

    private final EventRepository eventRepository;
      private final VenueRepository venuRepository;

      @Autowired
     public InventoryService(EventRepository eventRepository,VenueRepository VenuRepositor){
        this.eventRepository=eventRepository;
        this.venuRepository=VenuRepositor;
     }

   public List<EventInventoryResponse> getAllEvents() {
    final List<Event> events = eventRepository.findAll();

         return events.stream()
                .map(event -> EventInventoryResponse.builder()
                        .events(event.getName())                          
                        .capacity((long)event.getLeftCapacity())     
                        .venue(event.getVenue())                        
                        .build())
                .collect(Collectors.toList());
}


    public VenueInventoryResponse getVenueInformation(final Long venueId){
        final  Venue venue=venuRepository.findById(venueId).orElse(null);

        return VenueInventoryResponse.builder()
               .venueId(venue.getId()) 
                .venueName(venue.getName())
                .totalCapacity(venue.getTotalCapacity())
                .build();
    }

    public EventInventoryResponse getEventInventory(final Long eventId){
      final Event event = eventRepository.findById(eventId).orElse(null);

      return EventInventoryResponse.builder()
              .events(event.getName())
              .capacity((long)event.getLeftCapacity())
              .venue(event.getVenue())
              .ticketprice(event.getTicketprice())
              .eventId(event.getId())
              .build();
    }
    public void updateEventCapacity(final Long eventId,
                                    final Long ticketsBooked)
    {
      final Event event=eventRepository.findById(eventId).orElse(null);
      event.setLeftCapacity(event.getLeftCapacity()-ticketsBooked);
      eventRepository.saveAndFlush(event);                   
      log.info("updated event capacity for event id:{} with ticket booked :{}",eventId,ticketsBooked);
    }

}
