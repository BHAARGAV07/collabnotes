package com.collabnotes.controller;

import com.collabnotes.dto.DatabaseHealthResponse;
import com.collabnotes.dto.HealthResponse;
import com.collabnotes.service.DatabaseHealthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {
    private final DatabaseHealthService databaseHealthService;

    public HealthController(DatabaseHealthService databaseHealthService) {
        this.databaseHealthService = databaseHealthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP", "CollabNotes", "Backend is running successfully"));
    }

    @GetMapping("/database")
    public ResponseEntity<DatabaseHealthResponse> databaseHealth() {
        boolean available = databaseHealthService.isDatabaseAvailable();
        DatabaseHealthResponse response = available
                ? new DatabaseHealthResponse("UP", "PostgreSQL", "Database connection is available")
                : new DatabaseHealthResponse("DOWN", "PostgreSQL", "Database connection is unavailable");
        return ResponseEntity.status(available ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
