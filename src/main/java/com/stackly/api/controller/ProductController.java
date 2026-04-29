package com.stackly.api.controller;

import com.stackly.api.exception.ApiKeyMissingException;
import com.stackly.api.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final LogService logService;
    private final AtomicLong counter = new AtomicLong();

    private final List<Map<String, Object>> productList = new ArrayList<>();

    public ProductController(LogService logService) {
        this.logService = logService;
    }

    private void validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new ApiKeyMissingException("Missing X-API-KEY");
        }
    }

    // ✅ GET ALL PRODUCTS
    @GetMapping
    public List<Map<String, Object>> getProducts(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey) {

        validateApiKey(apiKey);
        logService.saveLog(request.getRequestURI(), "GET", 200);

        return productList;
    }

    // ✅ CREATE PRODUCT
    @PostMapping
    public Map<String, Object> createProduct(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @RequestBody Map<String, Object> product) {

        validateApiKey(apiKey);

        long id = counter.incrementAndGet();

        Map<String, Object> response = new HashMap<>(product);
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());

        productList.add(response);

        logService.saveLog(request.getRequestURI(), "POST", 201);

        return response;
    }

    // ✅ UPDATE PRODUCT
    @PutMapping("/{id}")
    public Map<String, Object> updateProduct(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @PathVariable Long id,
            @RequestBody Map<String, Object> product) {

        validateApiKey(apiKey);

        for (Map<String, Object> existing : productList) {
            if (existing.get("id").equals(id)) {

                existing.putAll(product);
                existing.put("id", id);
                existing.put("timestamp", LocalDateTime.now());

                logService.saveLog(request.getRequestURI(), "PUT", 200);

                return existing;
            }
        }

        throw new RuntimeException("Product not found with id: " + id);
    }

    // ✅ DELETE PRODUCT
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteProduct(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @PathVariable Long id) {

        validateApiKey(apiKey);

        productList.removeIf(p -> p.get("id").equals(id));

        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());
        response.put("message", "Product deleted successfully");

        logService.saveLog(request.getRequestURI(), "DELETE", 200);

        return response;
    }
}
