package com.example.reference_manager.service;

import com.example.reference_manager.dto.upload.*;
import com.example.reference_manager.model.Airline;
import com.example.reference_manager.model.Station;
import com.example.reference_manager.service.parser.CsvFileParser;
import com.example.reference_manager.service.parser.ExcelFileParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BulkUploadService Unit Tests")
class BulkUploadServiceTest {

    @Mock
    private AirlineService airlineService;

    @Mock
    private StationService stationService;

    @Mock
    private AircraftService aircraftService;

    @Mock
    private FlightTypeService flightTypeService;

    @Mock
    private CsvFileParser csvFileParser;

    @Mock
    private ExcelFileParser excelFileParser;

    @InjectMocks
    private BulkUploadService bulkUploadService;

    @Test
    @DisplayName("CSV dosyası Airline için başarıyla işlenmeli")
    void shouldUploadAirlineFromCsv() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("airlines.csv");
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream("data".getBytes()));

        AirlineUploadDto dto = new AirlineUploadDto();
        dto.setIata("TK");
        dto.setIcao("THY");
        dto.setName("Turkish Airlines");

        when(csvFileParser.parse(any(), eq(AirlineUploadDto.class))).thenReturn(List.of(dto));

        bulkUploadService.upload(file, BulkUploadType.AIRLINE);

        verify(airlineService).createAirline(any(Airline.class));
        verify(csvFileParser).parse(any(), eq(AirlineUploadDto.class));
    }

    @Test
    @DisplayName("Excel dosyası Station için başarıyla işlenmeli")
    void shouldUploadStationFromExcel() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("stations.xlsx");
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream("data".getBytes()));

        StationUploadDto dto = new StationUploadDto();
        dto.setIata("IST");
        dto.setName("Istanbul Airport");
        dto.setCity("Istanbul");
        dto.setCountry("Turkey");

        when(excelFileParser.parse(any(), eq(StationUploadDto.class))).thenReturn(List.of(dto));

        bulkUploadService.upload(file, BulkUploadType.STATION);

        verify(stationService).createStation(any(Station.class));
        verify(excelFileParser).parse(any(), eq(StationUploadDto.class));
    }
}
