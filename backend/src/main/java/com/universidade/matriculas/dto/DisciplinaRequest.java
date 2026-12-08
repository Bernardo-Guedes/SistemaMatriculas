package com.universidade.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record DisciplinaRequest(
        @NotBlank(message = "obrigatório") String codigo,
        @NotBlank(message = "obrigatório") String nome,
        @Min(value = 1, message = "deve ser maior que zero") int creditos,
        @PositiveOrZero(message = "não pode ser negativo") double valor,
        @NotBlank(message = "obrigatório") String cursoId,
        String professorId) {
}
