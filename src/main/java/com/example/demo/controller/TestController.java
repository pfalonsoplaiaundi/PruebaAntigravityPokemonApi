package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping
    public Map<String, String> getMethod() {
        return Map.of("message", "GET request received");
    }

    @PostMapping
    public Map<String, String> postMethod(@RequestBody Map<String, Object> body) {
        return Map.of("message", "POST request received", "data", body.toString());
    }

    @PutMapping
    public Map<String, String> putMethod(@RequestBody Map<String, Object> body) {
        return Map.of("message", "PUT request received", "data", body.toString());
    }

    @DeleteMapping
    public Map<String, String> deleteMethod() {
        return Map.of("message", "DELETE request received");
    }

    @PatchMapping
    public Map<String, String> patchMethod(@RequestBody Map<String, Object> body) {
        return Map.of("message", "PATCH request received", "data", body.toString());
    }
}
