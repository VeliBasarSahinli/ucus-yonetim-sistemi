package com.example.flight_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.flight_service.dto.FlightRequest;
import com.example.flight_service.entity.Flight;
import com.example.flight_service.service.FlightService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Slf4j
public class FlightController {

    private final FlightService flightService;
    private final com.example.flight_service.service.AlertService alertService;

    // ── RBAC Helper ──────────────────────────────────────────────────
    private void requireRole(String xRole, String... allowedRoles) {
        String role = (xRole != null) ? xRole : "ROLE_VIEWER";
        for (String allowed : allowedRoles) {
            if (role.equals(allowed))
                return;
        }
        throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Bu işlem için yetkiniz yok. Gerekli rol: " + String.join(" veya ", allowedRoles));
    }

    // ── READ (all roles) ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<?> getAllFlights(
            org.springframework.data.domain.Pageable pageable) {

        if (pageable.isPaged()) {
            return ResponseEntity.ok(flightService.getAllFlights(pageable));
        }
        List<Flight> flights = flightService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/stats/dashboard")
    public ResponseEntity<Map<String, Long>> getDashboardStats() {
        return ResponseEntity.ok(flightService.getDashboardStats());
    }

    @GetMapping("/alerts")
    public ResponseEntity<java.util.List<com.example.flight_service.dto.AlertDTO>> getAlerts() {
        return ResponseEntity.ok(alertService.getOperationalAlerts());
    }

    @GetMapping("/stats/weekly")
    public ResponseEntity<java.util.List<java.util.Map<String, Object>>> getWeeklyFlightStats(
            @RequestParam(required = false) java.time.LocalDate date) {
        return ResponseEntity.ok(flightService.getWeeklyFlightStats(date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(@PathVariable Long id) {
        Flight flight = flightService.getById(id);
        return ResponseEntity.ok(flight);
    }

    // ── WRITE (ADMIN + OPERATOR) ─────────────────────────────────────
    @PostMapping
    public ResponseEntity<Flight> createFlight(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid FlightRequest request) {
        requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Flight createdFlight = flightService.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFlight);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid FlightRequest request) {
        requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Flight updatedFlight = flightService.updateFlight(id, request);
        return ResponseEntity.ok(updatedFlight);
    }

    @PostMapping("/bulk-upload")
    public ResponseEntity<Map<String, Object>> bulkUpload(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestParam("file") MultipartFile file) {
        requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Map<String, Object> result = flightService.bulkUploadFlights(file);
        return ResponseEntity.ok(result);
    }

    // ── DELETE (ADMIN only) ──────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        requireRole(xRole, "ROLE_ADMIN");
        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }
}
