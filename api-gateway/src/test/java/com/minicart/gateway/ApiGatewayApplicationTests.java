
package com.minicart.gateway;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ApiGatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldRegisterAllFourServiceRoutes() {
        List<Route> routes = routeLocator.getRoutes().collectList().block();

        assertNotNull(routes);
        assertEquals(4, routes.size());

        Map<String, Route> routesById = routes.stream()
                .collect(Collectors.toMap(Route::getId, Function.identity()));

        assertTrue(routesById.containsKey("auth-service"));
        assertTrue(routesById.containsKey("product-service"));
        assertTrue(routesById.containsKey("cart-service"));
        assertTrue(routesById.containsKey("order-service"));
    }

    @Test
    void shouldConfigureCorrectDestinationUris() {
        List<Route> routes = routeLocator.getRoutes().collectList().block();

        assertNotNull(routes);

        Map<String, Route> routesById = routes.stream()
                .collect(Collectors.toMap(Route::getId, Function.identity()));

        assertEquals("http://localhost:8083",
                routesById.get("auth-service").getUri().toString());

        assertEquals("http://localhost:8081",
                routesById.get("product-service").getUri().toString());

        assertEquals("http://localhost:8084",
                routesById.get("cart-service").getUri().toString());

        assertEquals("http://localhost:8082",
                routesById.get("order-service").getUri().toString());
    }
}
