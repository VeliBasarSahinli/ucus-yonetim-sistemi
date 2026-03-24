package com.example.reference_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.reference_manager.model.Route;
import com.example.reference_manager.model.Station;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT r FROM Route r WHERE r.origin = :origin AND r.isActive = true")
    List<Route> findByOrigin(Station origin);

    @org.springframework.data.jpa.repository.Query("SELECT r FROM Route r WHERE r.origin = :origin AND r.destination = :destination AND r.isActive = true")
    java.util.Optional<Route> findByOriginAndDestination(Station origin, Station destination);

    @Override
    @org.springframework.data.jpa.repository.Query("SELECT r FROM Route r WHERE r.isActive = true")
    @org.springframework.lang.NonNull
    List<Route> findAll();
}
