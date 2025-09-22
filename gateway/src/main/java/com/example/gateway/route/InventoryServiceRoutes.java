
package com.example.gateway.route;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class InventoryServiceRoutes {

    @Bean
    public RouterFunction<ServerResponse> inventoryRouters(){
        return GatewayRouterFunctions.route("inventory-service")
            
            .route(RequestPredicates.path("/api/v1/ticket/venue/{venueId}"),
                    request->forwordWithPathVariable(request,"venueId", "http://localhost:8080/api/v1/ticket/venue/"))

            .route(RequestPredicates.path("/api/v1/ticket/events/{eventId}"),
                    request->forwordWithPathVariable(request,"eventId", "http://localhost:8080/api/v1/ticket/events/"))
                    .build();
    }


      private static ServerResponse forwordWithPathVariable(ServerRequest request,
                                                  String pathVariable,
                                                    String baseUrl) throws Exception{

        String value=request.pathVariable(pathVariable);
        return HandlerFunctions.http(baseUrl+value).handle(request);
      }

      @Bean
public RouterFunction<ServerResponse> inventoryServiceApiDocs() {
    return GatewayRouterFunctions.route("inventory-service-api-docs")
      .route(RequestPredicates.path("/docs/inventoryservice/v3/api-docs"),
       HandlerFunctions.http("http://localhost:8080/v3/api-docs"))
 // Inventory service port
        .filter(setPath("/v3/api-docs"))
        .build();
}

}

