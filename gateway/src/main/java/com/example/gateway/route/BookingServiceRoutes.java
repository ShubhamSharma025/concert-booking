package com.example.gateway.route;

import java.net.URI;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;

import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RequestPredicates;

@Configuration
public class BookingServiceRoutes {

    @Bean
    public RouterFunction<ServerResponse> bookingRoutes() {
        return GatewayRouterFunctions.route("booking-service")
            .route(RequestPredicates.POST("/api/v1/booking"),
                   HandlerFunctions.http("http://localhost:9090/api/v1/booking"))
            .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                "bookingServiceCircuitBreaker",
                URI.create("forward:/fallbackRoute")
            ))
            .build();
    }

    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return GatewayRouterFunctions.route("fallback-route")
            .GET("/fallbackRoute", 
                request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                         .body("Booking service is down, please try again later."))
            .build();
    }

    @Bean
    public RouterFunction<ServerResponse>bookingServiceApiDocs(){
        return GatewayRouterFunctions.route("booking-service-api-docs")
        .route(RequestPredicates.path("/docs/bookingService/v3/api-docs"),
               HandlerFunctions.http("http://localhost:9090/v3/api-docs"))
        .filter(setPath("/v3/api-docs"))
        .build();
    }
}
