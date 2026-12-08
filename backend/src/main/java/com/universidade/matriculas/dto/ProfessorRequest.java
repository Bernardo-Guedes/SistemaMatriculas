package com.universidade.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfessorRequest(
        @NotBlank(message = "obrigatório") String nome,
        @Email(message = "e-mail inválido") String email,
        @NotBlank(message = "obrigatório") String login,
        String senha,
        String departamento) {
}
