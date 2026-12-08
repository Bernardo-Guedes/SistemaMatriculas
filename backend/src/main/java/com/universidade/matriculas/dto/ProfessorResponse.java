package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.Professor;

public record ProfessorResponse(String id, String nome, String email, String login, String departamento) {

    public static ProfessorResponse de(Professor p) {
        return new ProfessorResponse(p.getId(), p.getNome(), p.getEmail(), p.getLogin(), p.getDepartamento());
    }
}
