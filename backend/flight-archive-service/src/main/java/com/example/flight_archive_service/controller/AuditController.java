package com.example.flight_archive_service.controller;

import com.example.flight_archive_service.entity.FlightArchive;
import com.example.flight_archive_service.repository.FlightArchiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final FlightArchiveRepository repository;

    @GetMapping
    public ResponseEntity<List<FlightArchive>> getAllLogs() {
        // En son eklenen 50 logu getir
        List<FlightArchive> logs = repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        if (logs.size() > 50) {
            logs = logs.subList(0, 50);
        }
        return ResponseEntity.ok(logs);
    }
}
