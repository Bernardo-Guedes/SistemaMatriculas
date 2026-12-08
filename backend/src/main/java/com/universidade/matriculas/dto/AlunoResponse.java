package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.Aluno;

public record AlunoResponse(String id, String nome, String email, String login, String matricula,
        String cursoId, String cursoNome) {

    public static AlunoResponse de(Aluno a, String cursoNome) {
        return new AlunoResponse(a.getId(), a.getNome(), a.getEmail(), a.getLogin(), a.getMatricula(),
                a.getCursoId(), cursoNome);
    }
}
