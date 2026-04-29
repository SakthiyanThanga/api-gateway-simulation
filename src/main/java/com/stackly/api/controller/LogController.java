package com.stackly.api.controller;

import com.stackly.api.dto.ApiResponse;
import com.stackly.api.service.LogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping
    public ApiResponse<?> getLogs() {
        return new ApiResponse<>(true, "Logs fetched", logService.getAllLogs());
    }
}