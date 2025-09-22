package com.example.ticketbooking.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ticketbooking.entity.Venue;

@Repository
public interface VenueRepository extends JpaRepository<Venue,Long> {
 
    // Venu findByName(final String name);
}
