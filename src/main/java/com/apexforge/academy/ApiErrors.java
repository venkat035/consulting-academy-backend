package com.apexforge.academy;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiErrors {

  private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);

  @ExceptionHandler(ResponseStatusException.class)
  public Map<String, String> handle(ResponseStatusException ex) {
    log.warn("HTTP {} response: {}", ex.getStatusCode().value(), ex.getReason());
    return Map.of("error", ex.getReason() != null ? ex.getReason() : ex.getStatusCode().toString());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public Map<String, String> handle(IllegalArgumentException ex) {
    log.warn("IllegalArgumentException: {}", ex.getMessage());
    return Map.of("error", ex.getMessage());
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public Map<String, String> handle(Exception ex) {
    log.error("Unhandled exception: {} - {}", ex.getClass().getName(), ex.getMessage(), ex);
    return Map.of("error", "Internal server error");
  }
}
