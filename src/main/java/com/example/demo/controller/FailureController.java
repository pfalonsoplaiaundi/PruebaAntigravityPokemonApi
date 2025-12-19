package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/failure")
public class FailureController {

    @GetMapping("/error")
    public void simulateError() {
        throw new RuntimeException("Simulated 500 Internal Server Error");
    }

    @GetMapping("/delay")
    public Map<String, String> simulateDelay(@RequestParam(defaultValue = "1000") long doc)
            throws InterruptedException {
        TimeUnit.MILLISECONDS.sleep(doc);
        return Map.of("message", "Response delayed by " + doc + "ms");
    }
}
