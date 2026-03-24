package com.example.reference_manager.service;

import com.example.reference_manager.dto.upload.*;
import com.example.reference_manager.model.*;
import com.example.reference_manager.service.parser.CsvFileParser;
import com.example.reference_manager.service.parser.ExcelFileParser;
import com.example.reference_manager.service.parser.FileParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BulkUploadService {

    private final AirlineService airlineService;
    private final StationService stationService;
    private final AircraftService aircraftService;
    private final FlightTypeService flightTypeService;
    private final CsvFileParser csvFileParser;
    private final ExcelFileParser excelFileParser;

    @Transactional
    public void upload(MultipartFile file, BulkUploadType type) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("Dosya adı boş olamaz");
        }

        FileParser parser = getParser(filename);

        try (InputStream inputStream = file.getInputStream()) {
            switch (type) {
                case AIRLINE -> processAirline(parser, inputStream);
                case STATION -> processStation(parser, inputStream);
                case AIRCRAFT -> processAircraft(parser, inputStream);
                case FLIGHT_TYPE -> processFlightType(parser, inputStream);
            }
        } catch (IOException e) {
            log.error("Dosya okuma hatası: {}", e.getMessage());
            throw new RuntimeException("Dosya işlenirken hata oluştu: " + e.getMessage(), e);
        }
    }

    private FileParser getParser(String filename) {
        if (filename.toLowerCase().endsWith(".csv")) {
            return csvFileParser;
        } else if (filename.toLowerCase().endsWith(".xlsx") || filename.toLowerCase().endsWith(".xls")) {
            return excelFileParser;
        }
        throw new IllegalArgumentException("Desteklenmeyen dosya formatı: " + filename);
    }

    private void processAirline(FileParser parser, InputStream inputStream) {
        List<AirlineUploadDto> dtos = parser.parse(inputStream, AirlineUploadDto.class);
        for (AirlineUploadDto dto : dtos) {
            Airline airline = new Airline();
            airline.setIata(dto.getIata());
            airline.setIcao(dto.getIcao());
            airline.setName(dto.getName());
            airline.setIsActive(true);
            try {
                // Upsert logic should be handled in service or we catch duplicate exception
                airlineService.createAirline(airline);
            } catch (Exception e) {
                log.warn("Airline kaydedilemedi: {} - Hata: {}", dto.getIata(), e.getMessage());
                // Continue processing other records? Or fail fast?
                // The implementation plan says "Hatalı satırları raporlayacak veya tüm işlemi
                // geri alacak (Transactional)."
                // Since method is transactional, throwing exception here rolls back EVERYTHING.
                // Assuming fail-fast for now.
                throw e;
            }
        }
        log.info("{} adet havayolu başarıyla yüklendi.", dtos.size());
    }

    private void processStation(FileParser parser, InputStream inputStream) {
        List<StationUploadDto> dtos = parser.parse(inputStream, StationUploadDto.class);
        for (StationUploadDto dto : dtos) {
            Station station = new Station();
            station.setIata(dto.getIata());
            station.setName(dto.getName());
            station.setCity(dto.getCity());
            station.setCountry(dto.getCountry());
            station.setIsActive(true);
            stationService.createStation(station);
        }
        log.info("{} adet istasyon başarıyla yüklendi.", dtos.size());
    }

    private void processAircraft(FileParser parser, InputStream inputStream) {
        List<AircraftUploadDto> dtos = parser.parse(inputStream, AircraftUploadDto.class);
        for (AircraftUploadDto dto : dtos) {
            Aircraft aircraft = new Aircraft();
            aircraft.setTypeCode(dto.getCode());
            aircraft.setModel(dto.getName());
            aircraft.setManufacturer(dto.getManufacturer());
            aircraft.setSeats(dto.getSeats() != null ? dto.getSeats() : 150); // Default seats if null
            aircraft.setIsActive(true);
            aircraftService.createAircraft(aircraft);
        }
        log.info("{} adet uçak tipi başarıyla yüklendi.", dtos.size());
    }

    private void processFlightType(FileParser parser, InputStream inputStream) {
        List<FlightTypeUploadDto> dtos = parser.parse(inputStream, FlightTypeUploadDto.class);
        for (FlightTypeUploadDto dto : dtos) {
            FlightType flightType = new FlightType();
            flightType.setCode(dto.getCode());
            flightType.setDescription(dto.getName());
            flightType.setIsActive(true);
            flightTypeService.createOrUpdateFlightType(flightType);
        }
        log.info("{} adet uçuş tipi başarıyla yüklendi.", dtos.size());
    }
}
