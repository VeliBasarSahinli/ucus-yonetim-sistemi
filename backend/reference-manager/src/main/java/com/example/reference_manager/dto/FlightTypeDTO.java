package com.example.reference_manager.dto;

import lombok.Data;
import com.example.reference_manager.model.FlightType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class FlightTypeDTO {
    @NotNull(message = "Ucus Tipiini Belirten Kod Bos Olamaz")
    @Size(min = 1, max = 1, message = "Ucus Tipiini Belirten Kod 1 karakter olmalidir")
    private String code;

    @NotNull(message = "Ucus Tipi Aciklamasi Bos Olamaz")
    @Size(min = 2, max = 100, message = "Ucus Tipi Aciklamasi en az 2, en fazla 100 karakter olmalidir")
    private String description;

    public FlightType toEntity() {
        FlightType entity = new FlightType();

        entity.setCode(this.getCode());
        entity.setDescription(this.getDescription());
        return entity;
    }

}
