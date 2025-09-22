package com.orders.client;

//import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class InventoryServiceClient {

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public ResponseEntity<Void> updateInventory(final Long eventId,
                                                 final Long ticketCount) {
      // inventoryServiceUrl, eventId, ticketCount);
        RestTemplate restTemplate = new RestTemplate();
        // return restTemplate.exchange(url, HttpMethod.PUT, null, String.class);
            final String url = inventoryServiceUrl + "/events/" + eventId + "/capacity/" + ticketCount;
                restTemplate.put(url, null);
            return ResponseEntity.ok().build();
    }               

}
