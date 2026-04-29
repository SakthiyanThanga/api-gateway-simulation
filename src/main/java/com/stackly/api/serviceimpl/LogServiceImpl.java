package com.stackly.api.serviceimpl;

import com.stackly.api.entity.RequestLog;
import com.stackly.api.repository.RequestLogRepository;
import com.stackly.api.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LogServiceImpl implements LogService {

    private final RequestLogRepository repository;

    public LogServiceImpl(RequestLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveLog(String path, String method, int status) {
        RequestLog log = new RequestLog();
        log.setRequestPath(path);
        log.setMethod(method);
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(status);

        repository.save(log);
    }

    @Override
    public List<RequestLog> getAllLogs() {
        return repository.findAll();
    }
}
