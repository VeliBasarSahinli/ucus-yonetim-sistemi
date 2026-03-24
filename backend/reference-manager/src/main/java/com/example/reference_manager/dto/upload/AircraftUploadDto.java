package com.example.reference_manager.dto.upload;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class AircraftUploadDto {
    @CsvBindByName(column = "Code")
    private String code;

    @CsvBindByName(column = "Name")
    private String name;

    @CsvBindByName(column = "Manufacturer")
    private String manufacturer;

    @CsvBindByName(column = "Seats")
    private Integer seats;
}
