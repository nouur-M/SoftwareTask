
package com.example.orders;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final List<String> orders = new ArrayList<>();

    @PostMapping
    public ResponseEntity<String> createOrder(
            @RequestParam String customer,
            @RequestParam String item) {

        try {
            String url = "http://localhost:8081/menu/price?item=" + item;

            Double price = restTemplate.getForObject(url, Double.class);

            if (price == null) {
                return ResponseEntity.badRequest()
                        .body("Error: item not on the menu");
            }

            orders.add(customer + ":" + item);

            return ResponseEntity.ok(
                    "Order for " + item + " costs " + price + " EGP");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Restaurant service unavailable");
        }
    }
}
