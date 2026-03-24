package com.example.reference_manager.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.reference_manager.model.Aircraft;

@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Aircraft a WHERE a.typeCode = :typeCode AND a.isActive = true")
    java.util.Optional<Aircraft> findByTypeCode(String typeCode);

    @org.springframework.data.jpa.repository.Query("SELECT a FROM Aircraft a WHERE a.manufacturer = :manufacturer AND a.isActive = true")
    List<Aircraft> findByManufacturer(String manufacturer);

    @Override
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Aircraft a WHERE a.isActive = true")
    @org.springframework.lang.NonNull
    List<Aircraft> findAll();
}
