package com.universidade.matriculas.dto;

import java.util.List;

import com.universidade.matriculas.model.Curso;

public record CursoResponse(String id, String nome, int creditos, List<String> disciplinaIds) {

    public static CursoResponse de(Curso c) {
        return new CursoResponse(c.getId(), c.getNome(), c.getCreditos(), List.copyOf(c.getDisciplinaIds()));
    }
}
