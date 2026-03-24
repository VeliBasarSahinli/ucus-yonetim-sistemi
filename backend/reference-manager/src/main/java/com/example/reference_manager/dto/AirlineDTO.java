// DATA TRANSFER OBJECT
package com.example.reference_manager.dto;

import lombok.Data;
import com.example.reference_manager.model.Airline;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class AirlineDTO {
    
    @NotNull(message = "ICAO kodu boş olamaz")
    @Size(min = 3, max = 3, message = "ICAO kodu tam 3 karakter olmalıdır")
    private String icao;

    @NotNull(message = "IATA kodu boş olamaz")
    @Size(min = 2, max = 2, message = "IATA kodu tam 2 karakter olmalıdır")
    private String iata;

    @NotNull(message = "Havayolu adı boş olamaz")
    @Size(min = 2, max = 100, message = "Havayolu adı en az 2 karakter olmalıdır")
    private String name;

    public Airline toEntity() {
        Airline entity = new Airline();

        entity.setIcao(this.getIcao());
        entity.setIata(this.getIata());
        entity.setName(this.getName());
        return entity;
    }
}
