package com.example.reference_manager.dto.upload;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class StationUploadDto {
    @CsvBindByName(column = "IATA")
    private String iata;

    @CsvBindByName(column = "Name")
    private String name;

    @CsvBindByName(column = "City")
    private String city;

    @CsvBindByName(column = "Country")
    private String country;
}
