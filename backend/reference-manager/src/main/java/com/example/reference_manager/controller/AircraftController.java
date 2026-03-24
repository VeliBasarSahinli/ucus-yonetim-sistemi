package com.example.reference_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.reference_manager.service.AircraftService;
import com.example.reference_manager.model.Aircraft;
import com.example.reference_manager.dto.AircraftDTO;
import com.example.reference_manager.util.RoleGuard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aircrafts")
@RequiredArgsConstructor

public class AircraftController {

    private final AircraftService aircraftService;

    @PostMapping
    public ResponseEntity<Aircraft> createAircraft(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid AircraftDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Aircraft aircraft = dto.toEntity();
        Aircraft savedAircraft = aircraftService.createAircraft(aircraft);
        return ResponseEntity.ok(savedAircraft);
    }

    @GetMapping
    public ResponseEntity<List<Aircraft>> getAllAircraft() {
        List<Aircraft> aircrafts = aircraftService.getAllAircraft();
        return ResponseEntity.ok(aircrafts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aircraft> getAircraftById(@PathVariable Long id) {
        Aircraft aircraft = aircraftService.getById(id);
        return ResponseEntity.ok(aircraft);
    }

    @GetMapping("/byTypeCode/{typeCode}")
    public ResponseEntity<Aircraft> getAircraftByTypeCode(@PathVariable String typeCode) {
        Aircraft aircraft = aircraftService.getByTypeCode(typeCode);
        return ResponseEntity.ok(aircraft);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aircraft> updateAircraft(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid AircraftDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Aircraft aircraft = dto.toEntity();
        Aircraft updatedAircraft = aircraftService.updateAircraft(id, aircraft);
        return ResponseEntity.ok(updatedAircraft);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAircraft(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN");
        aircraftService.deleteAircraft(id);
        return ResponseEntity.noContent().build();
    }

}
