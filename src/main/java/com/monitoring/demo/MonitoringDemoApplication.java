package com.monitoring.demo;

import java.time.Instant;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MonitoringDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitoringDemoApplication.class, args);
    }

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "service", "monitoring-backend",
                "status", "UP",
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/api/hello")
    public Map<String, Object> hello() {
        return Map.of(
                "message", "Prometheus & Spring Boot Actuator is running!",
                "metricsEndpoint", "/actuator/prometheus",
                "timestamp", Instant.now().toString()
        );
    }
}
