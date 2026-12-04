package com.stadiumconnect.dto;

import java.util.List;

public record SetorDetalhe(SetorResumo setor, List<SetorResumo> filhos) {}
