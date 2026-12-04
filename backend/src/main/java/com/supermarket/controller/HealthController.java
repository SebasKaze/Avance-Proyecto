package com.supermarket.controller;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@Tag(name = "0. Estado del Servicio", description = "Verificación de salud del API desplegada")
public class HealthController {

    @Hidden
    @GetMapping("/")
    public ResponseEntity<Void> rootRedirectToSwagger() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/swagger-ui/index.html"))
                .build();
    }

    @GetMapping("/api/health")
    @Operation(summary = "Verificar estado del servidor", description = "Endpoint de healthcheck para Render / monitoreo.")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "SuperMarket Express API",
                "timestamp", LocalDateTime.now().toString()
        );
    }
}
