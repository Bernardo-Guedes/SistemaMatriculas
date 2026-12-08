package com.universidade.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CursoRequest(
        @NotBlank(message = "obrigatório") String nome,
        @Min(value = 1, message = "deve ser maior que zero") int creditos) {
}
