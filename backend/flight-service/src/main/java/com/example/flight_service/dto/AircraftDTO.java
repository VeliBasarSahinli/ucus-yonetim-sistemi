package com.example.flight_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AircraftDTO {

    private Long id;
    private String typeCode;
    private String manufacturer;
    private String model;
}
