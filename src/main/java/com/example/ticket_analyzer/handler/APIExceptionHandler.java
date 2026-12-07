package com.example.ticket_analyzer.handler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestControllerAdvice
public class APIExceptionHandler
{
    @ExceptionHandler(RestClientException.class)
    ResponseEntity<Map<String, String>> llmUnavailable(RestClientException e) {
        return ResponseEntity.status(502)
                .body(Map.of("error", "The language model is unavailable or too slow"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> badInput(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .findFirst().orElse("Invalid request");
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }

    @ExceptionHandler(ModelOutputException.class)
    ResponseEntity<Map<String, String>> badModelOutput(ModelOutputException e) {
        return ResponseEntity.status(502).body(Map.of("error", "The model returned an unusable answer"));
    }
}
