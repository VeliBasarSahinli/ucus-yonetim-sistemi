package com.example.reference_manager.dto;

import lombok.Data;
import com.example.reference_manager.model.Aircraft;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
public class AircraftDTO {
    @NotNull(message = "Ucak Tip Kodu Bos Olamaz")
    @Size(min = 3, max = 4, message = "Ucak Tip Kodu min 3, max 4 karakter olmalidir")
    private String typeCode;

    @NotNull(message = "Uretici Firması Bos Olamaz")
    @Size(min = 2, max = 100, message = "Uretici Firması en az 2, en fazla 100 karakter olmalidir")
    private String manufacturer;

    @NotNull(message = "Koltuk Sayısı Bos Olamaz")
    @Min(value = 1, message = "Koltuk Sayısı en az 1 olmalidir")
    @Max(value = 1000, message = "Koltuk Sayısı en fazla 1000 olmalidir")
    private Integer seats;

    @Size(max = 100, message = "Model en fazla 100 karakter olabilir")
    private String model;

    public Aircraft toEntity() {
        Aircraft entity = new Aircraft();

        entity.setTypeCode(this.getTypeCode());
        entity.setManufacturer(this.getManufacturer());
        entity.setSeats(this.getSeats());
        entity.setModel(this.getModel());
        return entity;
    }
}