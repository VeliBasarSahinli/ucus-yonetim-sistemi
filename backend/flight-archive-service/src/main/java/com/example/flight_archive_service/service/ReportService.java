package com.example.flight_archive_service.service;

import com.example.flight_archive_service.repository.FlightArchiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class ReportService {

        private final FlightArchiveRepository repository;

        private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

        public Map<String, Object> getAnalytics(String startDate, String endDate) {
                Map<String, Object> stats = new HashMap<>();

                if (startDate == null || startDate.trim().isEmpty())
                        startDate = java.time.LocalDate.now().minusYears(1).toString(); // Default: Last 1 Year for
                                                                                        // General Status
                if (endDate == null || endDate.trim().isEmpty())
                        endDate = java.time.LocalDate.now().toString();

                try {
                        // Airline Distribution
                        List<Object[]> airlineData = repository.countFlightsByAirline();
                        Map<String, Long> airlines = airlineData.stream()
                                        .filter(row -> row[0] != null)
                                        .collect(Collectors.toMap(
                                                        row -> (String) row[0],
                                                        row -> ((Number) row[1]).longValue(),
                                                        (v1, v2) -> v1 // Merge function in case of duplicates
                                                                       // (shouldn't happen with group by)
                                        ));
                        stats.put("airlines", airlines);

                        // Status Distribution (Approximate from events)
                        List<Object[]> statusData = repository.countFlightsByStatus();
                        Map<String, Long> statuses = statusData.stream()
                                        .filter(row -> row[0] != null)
                                        .collect(Collectors.toMap(
                                                        row -> (String) row[0],
                                                        row -> ((Number) row[1]).longValue(),
                                                        (v1, v2) -> v2));
                        stats.put("statuses", statuses);

                        List<Object[]> dailyData = repository.getDailyFlightStats(startDate, endDate);
                        Map<String, Map<String, Long>> daily = new java.util.TreeMap<>(); // Sorted by date

                        for (Object[] row : dailyData) {
                                String date = (String) row[0];
                                String status = (String) row[1];
                                Long count = ((Number) row[2]).longValue();

                                daily.putIfAbsent(date, new HashMap<>());
                                Map<String, Long> dayStats = daily.get(date);

                                dayStats.merge("total", count, (a, b) -> a + b);

                                // Group statuses
                                if ("CANCELLED".equals(status)) {
                                        dayStats.merge("cancelled", count, (a, b) -> a + b);
                                } else if ("DELAYED".equals(status)) {
                                        dayStats.merge("delayed", count, (a, b) -> a + b);
                                } else if ("COMPLETED".equals(status) || "ARRIVED".equals(status)
                                                || "ON_TIME".equals(status)) {
                                        dayStats.merge("completed", count, (a, b) -> a + b);
                                } else {
                                        dayStats.merge("scheduled", count, (a, b) -> a + b);
                                }
                        }
                        stats.put("dailyActivity", daily);

                        // Route Performance (Business Intelligence)
                        List<Object[]> routeData = repository.getRouteStatistics(startDate, endDate);
                        List<Map<String, Object>> routes = routeData.stream().map(row -> {
                                Map<String, Object> map = new HashMap<>();
                                String origin = (String) row[0];
                                String destination = (String) row[1];
                                long total = ((Number) row[2]).longValue();
                                long delayed = ((Number) row[3]).longValue();
                                long cancelled = ((Number) row[4]).longValue();

                                map.put("route", origin + " -> " + destination);
                                map.put("total", total);
                                map.put("delayed", delayed);
                                map.put("cancelled", cancelled);

                                double onTime = total > 0 ? (double) (total - delayed - cancelled) / total * 100 : 0;
                                map.put("otp", Math.round(onTime * 10.0) / 10.0); // OTP: On-Time Performance %

                                return map;
                        }).collect(Collectors.toList());
                        stats.put("routePerformance", routes);

                        // Airline Performance Matrix (Bubble Chart)
                        List<Object[]> airlinePerfData = repository.getAirlinePerformanceMetrics(startDate, endDate);
                        List<Map<String, Object>> airlinePerf = airlinePerfData.stream().map(row -> {
                                Map<String, Object> map = new HashMap<>();
                                String airline = (String) row[0];
                                long total = ((Number) row[1]).longValue();
                                long onTime = ((Number) row[2]).longValue();
                                long issues = ((Number) row[3]).longValue();

                                map.put("airline", airline);
                                map.put("total", total);
                                map.put("issues", issues);

                                double otp = total > 0 ? (double) onTime / total * 100 : 0;
                                map.put("otp", Math.round(otp * 10.0) / 10.0);

                                return map;
                        }).collect(Collectors.toList());
                        stats.put("airlinePerformance", airlinePerf);

                } catch (Exception e) {
                        log.error("Failed to build analytics stats", e);
                        throw new org.springframework.web.server.ResponseStatusException(
                                        org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Analitik verileri oluşturulamadı: " + e.getMessage(), e);
                }

                return stats;
        }

        public List<Map<String, Object>> getDailyFlights(String date) {
                List<String> rawJsonList = repository.findLatestFlightsByDate(date);
                return parseJsonList(rawJsonList);
        }

        public List<Map<String, Object>> getDelayedFlights() {
                List<String> rawJsonList = repository.findLatestFlightsByStatus("DELAYED");
                return parseJsonList(rawJsonList);
        }

        public List<Map<String, Object>> getCancelledFlights() {
                List<String> rawJsonList = repository.findLatestFlightsByStatus("CANCELLED");
                return parseJsonList(rawJsonList);
        }

        private List<Map<String, Object>> parseJsonList(List<String> jsonList) {
                return jsonList.stream().map(json -> {
                        try {
                                return objectMapper.readValue(json,
                                                new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
                                                });
                        } catch (Exception e) {
                                log.error("JSON parse hatası: {}", e.getMessage(), e);
                                return null;
                        }
                }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
        }
}
