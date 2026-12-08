package com.universidade.matriculas.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CurriculoRequest(
        @NotBlank(message = "obrigatório (ex.: 2027/1)") String semestre,
        @NotEmpty(message = "selecione ao menos uma disciplina") List<String> disciplinaIds,
        @NotNull(message = "obrigatório") LocalDate dataInicio,
        @NotNull(message = "obrigatório") LocalDate dataFim) {
}
