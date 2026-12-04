package com.stadiumconnect.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record NovoSinal(
        @NotNull Long setorId,
        @NotNull @Min(-120) @Max(0) Integer sinal,
        LocalDateTime medidoEm) {}
