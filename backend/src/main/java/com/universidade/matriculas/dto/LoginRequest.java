package com.universidade.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "informe o usuário") String login,
        @NotBlank(message = "informe a senha") String senha) {
}
