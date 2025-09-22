package com.example.booking.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class BookingResponse {

// private long bookingId;
private Long userId;
private Long eventId;
private Long ticketCount;
private BigDecimal totalPrice;

}
