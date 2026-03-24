package com.example.reference_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.reference_manager.model.Station;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT s FROM Station s WHERE s.icao = :icao AND s.isActive = true")
    Optional<Station> findByIcao(String icao);

    @org.springframework.data.jpa.repository.Query("SELECT s FROM Station s WHERE s.iata = :iata AND s.isActive = true")
    Optional<Station> findByIata(String iata);

    @Override
    @org.springframework.data.jpa.repository.Query("SELECT s FROM Station s WHERE s.isActive = true")
    @org.springframework.lang.NonNull
    java.util.List<Station> findAll();
}
