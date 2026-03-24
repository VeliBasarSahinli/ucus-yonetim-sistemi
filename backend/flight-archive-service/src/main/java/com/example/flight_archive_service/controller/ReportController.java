package com.example.flight_archive_service.controller;

import com.example.flight_archive_service.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/audit/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String startDate,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(reportService.getAnalytics(startDate, endDate));
    }

    @GetMapping("/daily-list")
    public ResponseEntity<java.util.List<Map<String, Object>>> getDailyList(
            @org.springframework.web.bind.annotation.RequestParam String date) {
        return ResponseEntity.ok(reportService.getDailyFlights(date));
    }

    @GetMapping("/delays")
    public ResponseEntity<java.util.List<Map<String, Object>>> getDelays() {
        return ResponseEntity.ok(reportService.getDelayedFlights());
    }

    @GetMapping("/cancellations")
    public ResponseEntity<java.util.List<Map<String, Object>>> getCancellations() {
        return ResponseEntity.ok(reportService.getCancelledFlights());
    }
}
