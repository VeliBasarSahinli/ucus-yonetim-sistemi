package com.example.flight_archive_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.flight_archive_service.entity.FlightArchive;
import com.example.flight_archive_service.entity.FlightArchiveId;

@Repository
public interface FlightArchiveRepository extends JpaRepository<FlightArchive, FlightArchiveId> {
        // ikinci parametre olarak FlightArchiveId verilmesinin sebebi bileşik anahtar
        // olması.

        boolean existsByEventId(String eventId);

        @org.springframework.data.jpa.repository.Query(value = "SELECT CAST(payload AS jsonb) ->> 'airlineCode' as airline, COUNT(*) as count FROM archive_flights WHERE event_type = 'CREATED' GROUP BY CAST(payload AS jsonb) ->> 'airlineCode'", nativeQuery = true)
        java.util.List<Object[]> countFlightsByAirline();

        @org.springframework.data.jpa.repository.Query(value = "SELECT status, COUNT(*) as count FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') CAST(payload AS jsonb) ->> 'status' as status FROM archive_flights WHERE event_type IN ('CREATED', 'UPDATED') ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest_flights GROUP BY status", nativeQuery = true)
        java.util.List<Object[]> countFlightsByStatus();

        @org.springframework.data.jpa.repository.Query(value = "SELECT to_char(created_at, 'YYYY-MM-DD') as day, COUNT(*) as count FROM archive_flights GROUP BY day ORDER BY day DESC LIMIT 7", nativeQuery = true)
        java.util.List<Object[]> countEventsByDay();

        // R01: Günlük Uçuş Listesi (Belirli bir tarihteki uçuşların son durumu)
        @org.springframework.data.jpa.repository.Query(value = "SELECT CAST(payload AS TEXT) FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') payload, created_at FROM archive_flights WHERE CAST(payload AS jsonb) ->> 'flightDate' = :date ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest_flights", nativeQuery = true)
        java.util.List<String> findLatestFlightsByDate(String date);

        // R02 & R03: Gecikmeli veya İptal Edilen Uçuşlar (Delay & Cancellation)
        @org.springframework.data.jpa.repository.Query(value = "SELECT CAST(payload AS TEXT) FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') payload, created_at, CAST(payload AS jsonb) ->> 'status' as status FROM archive_flights ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest_flights WHERE status = :status", nativeQuery = true)
        java.util.List<String> findLatestFlightsByStatus(String status);

        @org.springframework.data.jpa.repository.Query(value = "SELECT " +
                        "CAST(payload AS jsonb) ->> 'flightDate' as flightDate, " +
                        "CAST(payload AS jsonb) ->> 'status' as status, " +
                        "COUNT(*) as count " +
                        "FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') payload, created_at " +
                        "      FROM archive_flights " +
                        "      ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest " +
                        "WHERE CAST(payload AS jsonb) ->> 'flightDate' >= :startDate AND CAST(payload AS jsonb) ->> 'flightDate' <= :endDate "
                        +
                        "GROUP BY flightDate, status " +
                        "ORDER BY flightDate ASC", nativeQuery = true)
        java.util.List<Object[]> getDailyFlightStats(String startDate, String endDate);

        @org.springframework.data.jpa.repository.Query(value = "SELECT " +
                        "CAST(payload AS jsonb) ->> 'originAirport' as origin, " +
                        "CAST(payload AS jsonb) ->> 'destinationAirport' as destination, " +
                        "COUNT(*) as total_flights, " +
                        "SUM(CASE WHEN CAST(payload AS jsonb) ->> 'status' = 'DELAYED' THEN 1 ELSE 0 END) as delayed_count, "
                        +
                        "SUM(CASE WHEN CAST(payload AS jsonb) ->> 'status' = 'CANCELLED' THEN 1 ELSE 0 END) as cancelled_count "
                        +
                        "FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') payload, created_at " +
                        "      FROM archive_flights " +
                        "      ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest " +
                        "WHERE CAST(payload AS jsonb) ->> 'flightDate' >= :startDate AND CAST(payload AS jsonb) ->> 'flightDate' <= :endDate "
                        +
                        "GROUP BY origin, destination " +
                        "ORDER BY total_flights DESC " +
                        "LIMIT 10", nativeQuery = true)
        java.util.List<Object[]> getRouteStatistics(String startDate, String endDate);

        @org.springframework.data.jpa.repository.Query(value = "SELECT " +
                        "CAST(payload AS jsonb) ->> 'airlineCode' as airline, " +
                        "COUNT(*) as total_flights, " +
                        "SUM(CASE WHEN CAST(payload AS jsonb) ->> 'status' NOT IN ('DELAYED', 'CANCELLED') THEN 1 ELSE 0 END) as on_time_count, "
                        +
                        "SUM(CASE WHEN CAST(payload AS jsonb) ->> 'status' IN ('DELAYED', 'CANCELLED') THEN 1 ELSE 0 END) as issue_count "
                        +
                        "FROM (SELECT DISTINCT ON (CAST(payload AS jsonb) ->> 'id') payload, created_at " +
                        "      FROM archive_flights " +
                        "      ORDER BY CAST(payload AS jsonb) ->> 'id', created_at DESC) as latest " +
                        "WHERE CAST(payload AS jsonb) ->> 'flightDate' >= :startDate AND CAST(payload AS jsonb) ->> 'flightDate' <= :endDate "
                        +
                        "GROUP BY airline " +
                        "HAVING COUNT(*) > 0 " +
                        "ORDER BY total_flights DESC", nativeQuery = true)
        java.util.List<Object[]> getAirlinePerformanceMetrics(String startDate, String endDate);
}