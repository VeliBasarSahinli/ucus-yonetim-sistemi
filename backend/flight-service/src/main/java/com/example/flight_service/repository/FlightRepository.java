package com.example.flight_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.flight_service.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, Long> {
        // O4 FIX: Return List (composite unique key means multiple rows possible)
        java.util.List<Flight> findAllByFlightNumber(String flightNumber);

        // 1.2 FIX: Exclude soft-deleted flights
        java.util.List<Flight> findByIsActiveTrue();

        org.springframework.data.domain.Page<Flight> findByIsActiveTrue(
                        org.springframework.data.domain.Pageable pageable);

        // O5 FIX: Detailed weekly stats with status breakdown (Native Query for
        // reliable String matching)
        @org.springframework.data.jpa.repository.Query(value = "SELECT f.flight_date as flightDate, " +
                        "COUNT(*) as count, " +
                        "CAST(SUM(CASE WHEN f.status IN ('SCHEDULED', 'BOARDING') THEN 1 ELSE 0 END) AS SIGNED) as scheduledCount, "
                        +
                        "CAST(SUM(CASE WHEN f.status IN ('COMPLETED', 'ARRIVED', 'DEPARTED') THEN 1 ELSE 0 END) as SIGNED) as completedCount, "
                        +
                        "CAST(SUM(CASE WHEN f.status IN ('DELAYED', 'CANCELLED') THEN 1 ELSE 0 END) as SIGNED) as delayedCount "
                        +
                        "FROM flights f " +
                        "WHERE f.is_active = true AND f.flight_date >= :startDate AND f.flight_date < :endDate " +
                        "GROUP BY f.flight_date " +
                        "ORDER BY f.flight_date ASC", nativeQuery = true)
        java.util.List<java.util.Map<String, Object>> findWeeklyFlightStats(
                        @org.springframework.data.repository.query.Param("startDate") java.time.LocalDate startDate,
                        @org.springframework.data.repository.query.Param("endDate") java.time.LocalDate endDate);

        // K2 FIX: Only count active flights in dashboard stats
        @org.springframework.data.jpa.repository.Query("SELECT new map(count(f) as total, sum(case when f.status = 'DELAYED' then 1 else 0 end) as delayed, sum(case when f.status = 'ON_TIME' or f.status = 'COMPLETED' then 1 else 0 end) as onTime) FROM Flight f WHERE f.isActive = true")
        java.util.Map<String, Long> getDashboardStats();

        // Scheduler Methods
        java.util.List<Flight> findByStatusInAndDepartureTimeBefore(
                        java.util.List<com.example.flight_service.entity.FlightStatus> statuses,
                        java.time.Instant time);

        java.util.List<Flight> findByStatusInAndArrivalTimeBefore(
                        java.util.List<com.example.flight_service.entity.FlightStatus> statuses,
                        java.time.Instant time);
}
