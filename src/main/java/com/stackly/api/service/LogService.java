package com.stackly.api.service;

import com.stackly.api.entity.RequestLog;

import java.util.List;

public interface LogService {

    void saveLog(String path, String method, int status);

    List<RequestLog> getAllLogs();
}