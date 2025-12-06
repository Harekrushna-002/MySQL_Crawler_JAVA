package com.example.mysqlcrawler.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleAnyException(Exception ex) {
        // Return minimal details for dev; remove stacktrace info in prod.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Internal Server Error",
                        "exception", ex.getClass().getName(),
                        "message", ex.getMessage() == null ? "n/a" : ex.getMessage()
                ));
    }
}
