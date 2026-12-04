package com.stadiumconnect.model;

public enum StatusSinal {
    BOM, MEDIO, CRITICO, SEM_DADOS;

    /** Regra do projeto: >= -60 bom, >= -75 médio, abaixo disso crítico. */
    public static StatusSinal deMedia(Double mediaDbm) {
        if (mediaDbm == null) return SEM_DADOS;
        if (mediaDbm >= -60) return BOM;
        if (mediaDbm >= -75) return MEDIO;
        return CRITICO;
    }
}
