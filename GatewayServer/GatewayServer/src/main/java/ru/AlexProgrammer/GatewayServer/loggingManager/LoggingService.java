package ru.AlexProgrammer.GatewayServer.loggingManager;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.core.NestedExceptionUtils.getRootCause;


@Service
public class LoggingService {

    public LoggingService() {
    }

    @PostConstruct
    public void init() {
        new File("logs/access").mkdirs();
        new File("logs/errors").mkdirs();
        if (!new File("logs/access").exists()) {
            throw new IllegalStateException("Failed to create logs directory");
        }
    }

    public String createAccessLogEntryJson(Message<?> message) {
        ServerWebExchange exchange = (ServerWebExchange) message.getPayload();
        Long startTime = message.getHeaders().get("startTime", Long.class);
        Long duration = message.getHeaders().get("duration", Long.class);

        var request = exchange.getRequest();
        var response = exchange.getResponse();

        Map<String, Object> logData = new LinkedHashMap<>();
        logData.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        logData.put("level", "INFO");
        logData.put("type", "ACCESS");
        logData.put("clientIp", request.getRemoteAddress() != null ?
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown");
        logData.put("url", request.getURI().toString());
        logData.put("path", request.getURI().getPath());
        logData.put("status", response.getStatusCode() != null ? response.getStatusCode().value() : 500);
        logData.put("contentLength", response.getHeaders().getContentLength());
        logData.put("durationMs", duration);
        logData.put("userAgent", request.getHeaders().getFirst("User-Agent"));
        logData.put("referer", request.getHeaders().getFirst("Referer"));

        try {
            return new ObjectMapper().writeValueAsString(logData);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to create JSON log entry\"}";
        }
    }

    public String createErrorLogEntryJson(Message<?> message) {
        ServerWebExchange exchange = (ServerWebExchange) message.getPayload();
        Long duration = message.getHeaders().get("duration", Long.class);

        var request = exchange.getRequest();
        var response = exchange.getResponse();
        Throwable error = exchange.getAttribute("error");

        Map<String, Object> logData = new LinkedHashMap<>();
        logData.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        logData.put("level", response.getStatusCode() != null &&
                response.getStatusCode().is5xxServerError() ? "ERROR" : "WARN");
        logData.put("type", "ERROR");
        logData.put("status", response.getStatusCode() != null ? response.getStatusCode().value() : 500);
        logData.put("url", request.getURI().toString());
        logData.put("clientIp", request.getRemoteAddress() != null ?
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown");
        logData.put("durationMs", duration);

        if (error != null) {
            Map<String, String> errorInfo = new HashMap<>();
            errorInfo.put("exception", error.getClass().getName());
            errorInfo.put("message", error.getMessage());

            Throwable rootCause = getRootCause(error);
            if (rootCause != null && rootCause != error) {
                errorInfo.put("rootCause", rootCause.getClass().getName());
                errorInfo.put("rootCauseMessage", rootCause.getMessage());
            }

            logData.put("error", errorInfo);
        }

        logData.put("userAgent", request.getHeaders().getFirst("User-Agent"));

        try {
            return new ObjectMapper().writeValueAsString(logData);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to create JSON log entry\"}";
        }
    }
}
