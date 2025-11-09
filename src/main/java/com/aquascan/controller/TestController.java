package com.aquascan.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String home() {
        return "Spring Boot is running successfully!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from AquaScan!";
    }
}
