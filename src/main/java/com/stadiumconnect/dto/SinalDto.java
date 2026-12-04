package com.stadiumconnect.dto;

import java.time.LocalDateTime;

public record SinalDto(Long id, Long setorId, int sinal, LocalDateTime medidoEm) {}
