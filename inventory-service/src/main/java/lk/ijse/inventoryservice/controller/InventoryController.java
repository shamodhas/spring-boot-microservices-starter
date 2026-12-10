package lk.ijse.inventoryservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 - ========================================================
 - Author  : Shamodha Sahan
 - GitHub  : https://github.com/shamodhas
 - Website : https://shamodha.com
 - ========================================================
 - Date    : 12/10/2026 10:51 PM
 - Project : microservice
 - ========================================================
 */

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @GetMapping
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("Inventory Service is running");
    }

    @GetMapping("/{skuCode}")
    public ResponseEntity<Boolean> isInStock(@PathVariable String skuCode) {
        return ResponseEntity.ok(true);
    }
}