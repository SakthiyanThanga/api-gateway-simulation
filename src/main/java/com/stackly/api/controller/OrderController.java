package com.stackly.api.controller;

import com.stackly.api.exception.ApiKeyMissingException;
import com.stackly.api.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final LogService logService;
    private final AtomicLong counter = new AtomicLong();

    // 🔥 In-memory order storage
    private final List<Map<String, Object>> orderList = new ArrayList<>();

    public OrderController(LogService logService) {
        this.logService = logService;
    }

    // 🔐 API KEY CHECK
    private void validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new ApiKeyMissingException("Missing X-API-KEY");
        }
    }

    // ✅ PLACE ORDER
    @PostMapping
    public Map<String, Object> placeOrder(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @RequestBody Map<String, Object> order) {

        validateApiKey(apiKey);

        long id = counter.incrementAndGet();

        Map<String, Object> response = new HashMap<>(order);
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());

        orderList.add(response);

        logService.saveLog(request.getRequestURI(), "POST", 201);

        return response;
    }

    // ✅ GET ALL ORDERS
    @GetMapping
    public List<Map<String, Object>> getOrders(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey) {

        validateApiKey(apiKey);

        logService.saveLog(request.getRequestURI(), "GET", 200);

        return orderList;
    }
}
