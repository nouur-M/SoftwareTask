
package com.example.restaurant;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/menu")
public class RestaurantController {

    private final Map<String, Double> menu =
        new ConcurrentHashMap<>(Map.of(
            "pizza", 120.0,
            "burger", 90.0
        ));

    @GetMapping("/price")
    public Double getPrice(@RequestParam String item) {
        return menu.get(item);
    }

    @PostMapping("/price")
    public String updatePrice(
            @RequestParam String item,
            @RequestParam Double price) {

        menu.put(item, price);
        return "Price updated successfully";
    }
}
