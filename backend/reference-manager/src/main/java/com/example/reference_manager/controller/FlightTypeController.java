package com.example.reference_manager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.reference_manager.service.FlightTypeService;
import com.example.reference_manager.dto.FlightTypeDTO;
import com.example.reference_manager.model.FlightType;
import com.example.reference_manager.util.RoleGuard;
import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/flighttypes")
@RequiredArgsConstructor
public class FlightTypeController {

    private final FlightTypeService flightTypeService;

    @PostMapping
    public ResponseEntity<FlightType> createOrUpdateFlightType(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid FlightTypeDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        FlightType flightType = dto.toEntity();
        FlightType savedFlightType = flightTypeService.createOrUpdateFlightType(flightType);
        return ResponseEntity.ok(savedFlightType);
    }

    @GetMapping
    public ResponseEntity<List<FlightType>> getAllFlightTypes() {
        List<FlightType> flightTypes = flightTypeService.getAllFlightTypes();
        return ResponseEntity.ok(flightTypes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightType> getFlightTypeById(@PathVariable Long id) {
        FlightType flightType = flightTypeService.getById(id);
        return ResponseEntity.ok(flightType);
    }

    @GetMapping("/byCode/{code}")
    public ResponseEntity<FlightType> getFlightTypeByCode(@PathVariable String code) {
        FlightType flightType = flightTypeService.getByCode(code);
        return ResponseEntity.ok(flightType);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlightType> updateFlightType(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid FlightTypeDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        FlightType flightType = dto.toEntity();
        FlightType updatedFlightType = flightTypeService.updateFlightType(id, flightType);
        return ResponseEntity.ok(updatedFlightType);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlightType(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN");
        flightTypeService.deleteFlightType(id);
        return ResponseEntity.noContent().build();
    }
}
