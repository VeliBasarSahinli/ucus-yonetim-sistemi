package com.example.reference_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.reference_manager.service.StationService;
import com.example.reference_manager.dto.StationDTO;
import com.example.reference_manager.model.Station;
import com.example.reference_manager.util.RoleGuard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    @PostMapping
    public ResponseEntity<Station> createStation(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid StationDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Station station = dto.toEntity();
        Station savedStation = stationService.createStation(station);
        return ResponseEntity.ok(savedStation);
    }

    @GetMapping
    public ResponseEntity<List<Station>> getAllStations() {
        List<Station> stations = stationService.getAllStations();
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable Long id) {
        Station station = stationService.getById(id);
        return ResponseEntity.ok(station);
    }

    @GetMapping("/byIata/{iata}")
    public ResponseEntity<Station> getStationByIata(@PathVariable String iata) {
        Station station = stationService.getByIata(iata);
        return ResponseEntity.ok(station);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Station> updateStation(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid StationDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Station station = dto.toEntity();
        Station updatedStation = stationService.updateStation(id, station);
        return ResponseEntity.ok(updatedStation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStation(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN");
        stationService.deleteStation(id);
        return ResponseEntity.noContent().build();
    }
}
