package lk.ijse.orderservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lk.ijse.orderservice.client.InventoryClient;
import org.springframework.stereotype.Service;

/**
 - ========================================================
 - Author  : Shamodha Sahan
 - GitHub  : https://github.com/shamodhas
 - Website : https://shamodha.com
 - ========================================================
 - Date    : 12/10/2026 10:52 PM
 - Project : microservice
 - ========================================================
 */

@Service
public class OrderService {

    private final InventoryClient inventoryClient;

    public OrderService(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackOrder")
    public String placeOrder(String skuCode) {
        Boolean inStock = inventoryClient.isInStock(skuCode);
        if (Boolean.TRUE.equals(inStock)) {
            return "Order Placed Successfully for " + skuCode;
        }
        return "Product Out of Stock";
    }

    public String fallbackOrder(String skuCode, Throwable throwable) {
        return "Inventory Service Unavailable. Fallback triggered for " + skuCode;
    }
}