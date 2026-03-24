package com.example.reference_manager.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class RouteDTO {

    @NotNull(message = "Kalkış havalimanı IATA kodu boş olamaz")
    @Size(min = 3, max = 3, message = "Kalkış havalimanı IATA kodu tam 3 karakter olmalıdır")
    private String origin;

    @NotNull(message = "Varış havalimanı IATA kodu boş olamaz")
    @Size(min = 3, max = 3, message = "Varış havalimanı IATA kodu tam 3 karakter olmalıdır")
    private String destination;
}
