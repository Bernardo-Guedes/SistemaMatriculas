package com.universidade.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** A senha é obrigatória no cadastro; na edição, se vier vazia, a senha atual é mantida. */
public record AlunoRequest(
        @NotBlank(message = "obrigatório") String nome,
        @Email(message = "e-mail inválido") String email,
        @NotBlank(message = "obrigatório") String login,
        String senha,
        @NotBlank(message = "obrigatório") String matricula,
        @NotBlank(message = "obrigatório") String cursoId) {
}
