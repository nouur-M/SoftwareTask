
package com.example.orders;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Dependency abstraction
interface RestaurantClient {
    Double getPrice(String item);
}

// Restaurant communication implementation
@Service
class RestaurantClientImpl implements RestaurantClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Double getPrice(String item) {
        String url = "http://localhost:8081/menu/price?item=" + item;
        return restTemplate.getForObject(url, Double.class);
    }
}

// Order service abstraction
interface OrderManager {
    String createOrder(String customer, String item);
}

// Order business logic
@Service
class OrderManagerImpl implements OrderManager {

    private final RestaurantClient restaurantClient;
    private final List<String> orders = new ArrayList<>();

    public OrderManagerImpl(RestaurantClient restaurantClient) {
        this.restaurantClient = restaurantClient;
    }

    @Override
    public String createOrder(String customer, String item) {
        Double price = restaurantClient.getPrice(item);

        if (price == null) {
            throw new IllegalArgumentException("Item not on the menu");
        }

        orders.add(customer + ":" + item);

        return "Order for " + item + " costs " + price + " EGP";
    }
}

// Controller: handles HTTP requests only
@RestController
@RequestMapping("/orders")
public class OrdersController {

    private final OrderManager orderManager;

    public OrdersController(OrderManager orderManager) {
        this.orderManager = orderManager;
    }

    @PostMapping
    public ResponseEntity<String> createOrder(
            @RequestParam String customer,
            @RequestParam String item) {

        try {
            return ResponseEntity.ok(
                    orderManager.createOrder(customer, item));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Restaurant service unavailable");
        }
    }
}