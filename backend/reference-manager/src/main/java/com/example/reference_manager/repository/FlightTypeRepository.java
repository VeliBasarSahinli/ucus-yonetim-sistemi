package com.example.reference_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.reference_manager.model.FlightType;

@Repository
public interface FlightTypeRepository extends JpaRepository<FlightType, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT f FROM FlightType f WHERE f.code = :code AND f.isActive = true")
    Optional<FlightType> findByCode(String code);

    @Override
    @org.springframework.data.jpa.repository.Query("SELECT f FROM FlightType f WHERE f.isActive = true")
    @org.springframework.lang.NonNull
    java.util.List<FlightType> findAll();
}
