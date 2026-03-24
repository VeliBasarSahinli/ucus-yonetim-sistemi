package com.example.reference_manager.dto;

import lombok.Data;
import com.example.reference_manager.model.Station;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class StationDTO {

    @NotNull(message = "Havalimanı ICAO kodu boş olamaz")
    @Size(min = 4, max = 4, message = "Havalimanı ICAO kodu tam 4 karakter olmalıdır")
    private String icao;

    @NotNull(message = "Havalimanı IATA kodu boş olamaz")
    @Size(min = 3, max = 3, message = "Havalimanı IATA kodu tam 3 karakter olmalıdır")
    private String iata;

    @NotNull(message = "Havalimanı adı boş olamaz")
    @Size(min = 2, max = 100, message = "Havalimanı adı en az 2, en fazla 100 karakter olmalıdır")
    private String name;

    @NotNull(message = "Havalimanı ülkesi boş olamaz")
    @Size(min = 2, max = 100, message = "Havalimanı ülkesi en az 2, en fazla 100 karakter olmalıdır")
    private String country;

    public Station toEntity() {
        Station entity = new Station();

        entity.setIcao(this.getIcao());
        entity.setIata(this.getIata());
        entity.setName(this.getName());
        entity.setCountry(this.getCountry());
        return entity;
    }

}
