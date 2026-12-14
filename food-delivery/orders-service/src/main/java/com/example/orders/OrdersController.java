package com.example.orders;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// I & D: Focused interface for fetching item prices from the Restaurant service
interface MenuPriceClient {
    Optional<Double> getPrice(String item);
}

// S, L & O: Calls restaurant-service over HTTP and caches rarely changing prices
// for 30x Friday evening spikes; can be swapped with a test double without changing OrderService
@Component
class HttpMenuPriceClient implements MenuPriceClient {
    private final RestClient restaurantRestClient;
    private final Map<String, Double> priceCache = new ConcurrentHashMap<>();

    HttpMenuPriceClient(RestClient restaurantRestClient) {
        this.restaurantRestClient = restaurantRestClient;
    }

    @Override
    public Optional<Double> getPrice(String item) {
        try {
            Double price = restaurantRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/menu/price")
                            .queryParam("item", item)
                            .build())
                    .retrieve()
                    .body(Double.class);

            if (price != null) {
                priceCache.put(item, price);
                return Optional.of(price);
            }
            return Optional.empty();
        } catch (Exception ex) {
            // Fallback to cached price if restaurant-service is momentarily busy/unreachable
            return Optional.ofNullable(priceCache.get(item));
        }
    }
}

// D & O: Abstraction for order storage so storage can evolve independently
interface OrderRepository {
    void save(String customer, String item);
    List<String> findAll();
}

// S: Solely responsible for storing orders owned by Orders service
@Repository
class InMemoryOrderRepository implements OrderRepository {
    private final List<String> orders = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void save(String customer, String item) {
        orders.add(customer + ":" + item);
    }

    @Override
    public List<String> findAll() {
        return List.copyOf(orders);
    }
}

// S & D: Handles order placement logic; depends on abstractions, not concrete HTTP/storage classes
@Service
class OrderService {
    private final MenuPriceClient menuPriceClient;
    private final OrderRepository orderRepository;

    OrderService(MenuPriceClient menuPriceClient, OrderRepository orderRepository) {
        this.menuPriceClient = menuPriceClient;
        this.orderRepository = orderRepository;
    }

    public String placeOrder(String customer, String item) {
        Optional<Double> priceOpt = menuPriceClient.getPrice(item);
        if (priceOpt.isEmpty()) {
            return "Error: not on the menu";
        }
        double price = priceOpt.get();
        orderRepository.save(customer, item);
        return "Order for " + item + " costs " + price + " EGP";
    }

    public List<String> getOrders() {
        return orderRepository.findAll();
    }
}

// S: Thin HTTP endpoint mapping requests to OrderService
@RestController
public class OrdersController {
    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        return orderService.placeOrder(customer, item);
    }

    @GetMapping("/orders")
    public List<String> orders() {
        return orderService.getOrders();
    }
}