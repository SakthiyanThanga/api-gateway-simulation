package com.stackly.api.controller;

import com.stackly.api.exception.ApiKeyMissingException;
import com.stackly.api.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final LogService logService;
    private final AtomicLong counter = new AtomicLong();

    private final List<Map<String, Object>> userList = new ArrayList<>();

    public UserController(LogService logService) {
        this.logService = logService;
    }

    private void validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new ApiKeyMissingException("Missing X-API-KEY");
        }
    }

    // ✅ GET ALL USERS
    @GetMapping
    public List<Map<String, Object>> getUsers(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey) {

        validateApiKey(apiKey);
        logService.saveLog(request.getRequestURI(), "GET", 200);

        return userList;
    }

    // ✅ CREATE USER
    @PostMapping
    public Map<String, Object> createUser(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @RequestBody Map<String, Object> user) {

        validateApiKey(apiKey);

        long id = counter.incrementAndGet();

        Map<String, Object> response = new HashMap<>(user);
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());

        userList.add(response);

        logService.saveLog(request.getRequestURI(), "POST", 201);

        return response;
    }

    // ✅ UPDATE USER
    @PutMapping("/{id}")
    public Map<String, Object> updateUser(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @PathVariable Long id,
            @RequestBody Map<String, Object> user) {

        validateApiKey(apiKey);

        for (Map<String, Object> existing : userList) {
            if (existing.get("id").equals(id)) {

                existing.putAll(user);
                existing.put("id", id);
                existing.put("timestamp", LocalDateTime.now());

                logService.saveLog(request.getRequestURI(), "PUT", 200);

                return existing;
            }
        }

        throw new RuntimeException("User not found with id: " + id);
    }

    // ✅ DELETE USER
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteUser(
            HttpServletRequest request,
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @PathVariable Long id) {

        validateApiKey(apiKey);

        userList.removeIf(u -> u.get("id").equals(id));

        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());
        response.put("message", "User deleted successfully");

        logService.saveLog(request.getRequestURI(), "DELETE", 200);

        return response;
    }
}
