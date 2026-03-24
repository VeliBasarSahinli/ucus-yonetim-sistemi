package com.example.reference_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.reference_manager.service.AirlineService;
import com.example.reference_manager.dto.AirlineDTO;
import com.example.reference_manager.model.Airline;
import com.example.reference_manager.util.RoleGuard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/airlines")
@RequiredArgsConstructor
public class AirlineController {

    private final AirlineService airlineService;

    @PostMapping
    public ResponseEntity<Airline> createAirline(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid AirlineDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Airline airline = dto.toEntity();
        Airline savedAirline = airlineService.createAirline(airline);
        return ResponseEntity.ok(savedAirline);
    }

    @GetMapping
    public ResponseEntity<List<Airline>> getAllAirlines() {
        List<Airline> airlines = airlineService.getAllAirlines();
        return ResponseEntity.ok(airlines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Airline> getAirlineById(@PathVariable Long id) {
        Airline airline = airlineService.getById(id);
        return ResponseEntity.ok(airline);
    }

    @GetMapping("/byIata/{iata}")
    public ResponseEntity<Airline> getAirlineByIata(@PathVariable String iata) {
        Airline airline = airlineService.getByIata(iata);
        return ResponseEntity.ok(airline);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Airline> updateAirline(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid AirlineDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Airline airline = dto.toEntity();
        Airline updatedAirline = airlineService.updateAirline(id, airline);
        return ResponseEntity.ok(updatedAirline);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAirline(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN");
        airlineService.deleteAirline(id);
        return ResponseEntity.noContent().build();
    }
}
