package com.example.reference_manager.dto.upload;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class AirlineUploadDto {
    @CsvBindByName(column = "IATA")
    private String iata;

    @CsvBindByName(column = "ICAO")
    private String icao;

    @CsvBindByName(column = "Name")
    private String name;
}
