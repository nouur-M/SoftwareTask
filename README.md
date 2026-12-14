## 3. Prove It

### a. System Behavior Unchanged
Both services run as independent Spring Boot applications (`restaurant-service` on port `8081` and `orders-service` on port `8082`) and preserve the expected system behavior:

| Request | Expected Response | Verified Output |
| :--- | :--- | :--- |
| `GET http://localhost:8081/menu/price?item=pizza` | `120.0` | `120.0` |
| `POST http://localhost:8082/orders?customer=Ali&item=pizza` | `Order for pizza costs 120.0 EGP` | `Order for pizza costs 120.0 EGP` |
| `POST http://localhost:8082/orders?customer=Ali&item=sushi` | `Error: not on the menu` | `Error: not on the menu` |
| `GET http://localhost:8082/orders` | `["Ali:pizza"]` | `["Ali:pizza"]` |

### b. How the New Design Solves the Team's Problem
* **Independent deployment & separate processes:** `restaurant-service` and `orders-service` are separated into their own Maven modules (`pom.xml`) and run on distinct ports (`8081` and `8082`), allowing teams to build, run, and deploy services independently without coupling their lifecycles.
* **Domain ownership & HTTP integration:** Menu pricing lives in `restaurant-service`, while `orders-service` retrieves prices dynamically over HTTP via `RestClient` and stores orders in its own domain.
* **Maintainability & extensibility (SOLID):** Controllers, services, repositories, and interface abstractions (`MenuRepository`, `MenuPriceClient`) separate concerns and let implementations be swapped or extended with minimal impact on core business logic.


