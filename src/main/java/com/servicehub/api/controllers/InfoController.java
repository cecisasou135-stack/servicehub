package com.servicehub.api.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/info")
public class InfoController {

    @GetMapping
    public Map<String, String> info() {
        return Map.of(
            "name", "ServiceHub API",
            "version", "1.0.0",
            "status", "UP"
        );
    }
}