// DATA TRANSFER OBJECT
// DİKKAT: reference-manager içerisinde biz veri üretirdik, ancak bu DTO artık REDİS'ten okumak için kullanılıyor.
package com.example.flight_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AirlineDTO {
    private Long id;
    private String iata; // Redis'teki alan adı "iata" ise burası da "iata" olmalı
    private String name;
}