package com.stadiumconnect.dto;

import com.stadiumconnect.model.StatusSinal;

public record SetorResumo(Long id, String nome, Long paiId, StatusSinal status, Double mediaDbm, long medicoes) {}
