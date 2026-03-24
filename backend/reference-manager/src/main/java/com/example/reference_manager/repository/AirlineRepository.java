package com.example.reference_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.reference_manager.model.Airline;

@Repository
public interface AirlineRepository extends JpaRepository<Airline, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Airline a WHERE a.iata = :iata AND a.isActive = true")
    java.util.Optional<Airline> findByIata(String iata);

    @Override
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Airline a WHERE a.isActive = true")
    @org.springframework.lang.NonNull
    java.util.List<Airline> findAll();

    // ID, Airline'ın primary key'i

    // Ayrıca JpaRepository'nin extendi sayesinde save, findById, findAll, delete
    // gibi metotlara sahip oluyoruz. Her şeyi kendisi sağlıyor.

}
