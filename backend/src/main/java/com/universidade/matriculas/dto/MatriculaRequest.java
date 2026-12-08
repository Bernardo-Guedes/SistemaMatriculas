package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.TipoMatricula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotBlank(message = "obrigatório") String disciplinaId,
        @NotNull(message = "informe OBRIGATORIA ou OPTATIVA") TipoMatricula tipo) {
}
