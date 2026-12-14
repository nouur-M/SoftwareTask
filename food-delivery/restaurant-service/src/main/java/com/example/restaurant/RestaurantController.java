package com.example.restaurant;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// D & O: Abstraction for menu data access
interface MenuRepository {
    Optional<Double> findPriceByItem(String item);
    void savePrice(String item, double price);
}

// S: Solely responsible for storing/retrieving menu data
@Repository
class InMemoryMenuRepository implements MenuRepository {
    private final Map<String, Double> menuPrices =
            new ConcurrentHashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    @Override
    public Optional<Double> findPriceByItem(String item) {
        return Optional.ofNullable(menuPrices.get(item));
    }

    @Override
    public void savePrice(String item, double price) {
        menuPrices.put(item, price);
    }
}

// S & D: Business logic for menu prices, depending on MenuRepository abstraction
@Service
class MenuService {
    private final MenuRepository menuRepository;

    MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public Optional<Double> getPrice(String item) {
        return menuRepository.findPriceByItem(item);
    }

    public void setPrice(String item, double price) {
        menuRepository.savePrice(item, price);
    }
}

// S: Thin HTTP layer only; delegates business logic to MenuService
@RestController
@RequestMapping("/menu")
public class RestaurantController {
    private final MenuService menuService;

    public RestaurantController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/price")
    public ResponseEntity<Double> price(@RequestParam String item) {
        return menuService.getPrice(item)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(null));
    }

    @PutMapping("/price")
    public String updatePrice(@RequestParam String item, @RequestParam double price) {
        menuService.setPrice(item, price);
        return "Updated " + item + " to " + price + " EGP";
    }
}