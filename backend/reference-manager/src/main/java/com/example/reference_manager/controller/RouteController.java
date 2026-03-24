package com.example.reference_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.reference_manager.service.RouteService;
import com.example.reference_manager.repository.StationRepository;
import com.example.reference_manager.model.Route;
import com.example.reference_manager.model.Station;
import com.example.reference_manager.dto.RouteDTO;
import com.example.reference_manager.exception.ResourceNotFoundException;
import com.example.reference_manager.util.RoleGuard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;
    private final StationRepository stationRepository;

    @PostMapping
    public ResponseEntity<Route> createOrUpdateRoute(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestBody @Valid RouteDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Station originStation = stationRepository.findByIata(dto.getOrigin())
                .orElseThrow(() -> new ResourceNotFoundException("Kalkış istasyonu", dto.getOrigin()));
        Station destinationStation = stationRepository.findByIata(dto.getDestination())
                .orElseThrow(() -> new ResourceNotFoundException("Varış istasyonu", dto.getDestination()));

        Route route = new Route();
        route.setOrigin(originStation);
        route.setDestination(destinationStation);

        Route savedRoute = routeService.createOrUpdateRoute(route);
        return ResponseEntity.ok(savedRoute);
    }

    @GetMapping
    public ResponseEntity<List<Route>> getAllRoutes() {
        List<Route> routes = routeService.getAllRoutes();
        return ResponseEntity.ok(routes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Route> getRouteById(@PathVariable Long id) {
        Route route = routeService.getById(id);
        return ResponseEntity.ok(route);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Route> updateRoute(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id,
            @RequestBody @Valid RouteDTO dto) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        Station originStation = stationRepository.findByIata(dto.getOrigin())
                .orElseThrow(() -> new ResourceNotFoundException("Kalkış istasyonu", dto.getOrigin()));
        Station destinationStation = stationRepository.findByIata(dto.getDestination())
                .orElseThrow(() -> new ResourceNotFoundException("Varış istasyonu", dto.getDestination()));

        Route route = new Route();
        route.setOrigin(originStation);
        route.setDestination(destinationStation);

        Route updatedRoute = routeService.updateRoute(id, route);
        return ResponseEntity.ok(updatedRoute);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoute(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @PathVariable Long id) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN");
        routeService.deleteRoute(id);
        return ResponseEntity.noContent().build();
    }
}
