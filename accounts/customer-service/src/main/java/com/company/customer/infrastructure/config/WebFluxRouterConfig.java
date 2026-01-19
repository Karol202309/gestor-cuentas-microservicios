package com.company.customer.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
import java.net.URI;

@Configuration
public class WebFluxRouterConfig {

    /**
     * Redirige las rutas raíz y swagger-ui/index.html a swagger-ui.html
     */
    @Bean
    public RouterFunction<ServerResponse> swaggerRedirectRouter() {
        return route(GET("/"), request ->
                ServerResponse.permanentRedirect(URI.create("http://localhost:8080/swagger-ui.html")).build()
            )
            .andRoute(GET("/swagger-ui/index.html"), request ->
                ServerResponse.permanentRedirect(URI.create("http://localhost:8080/swagger-ui.html")).build()
            )
            .andRoute(GET("/swagger-ui"), request ->
                ServerResponse.permanentRedirect(URI.create("http://localhost:8080/swagger-ui.html")).build()
            );
    }
}

