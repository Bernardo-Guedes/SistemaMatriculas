package com.universidade.matriculas.dto;

import java.time.LocalDate;
import java.util.List;

import com.universidade.matriculas.model.StatusPeriodo;

public record CurriculoResponse(String id, String semestre, LocalDate dataInicio, LocalDate dataFim,
        StatusPeriodo statusPeriodo, boolean periodoAberto, List<DisciplinaResponse> disciplinas) {
}
