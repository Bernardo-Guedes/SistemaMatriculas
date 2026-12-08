package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.TipoMatricula;

/** Linha da lista de alunos matriculados em uma disciplina (visão do professor). */
public record AlunoMatriculadoResponse(String matriculaId, String alunoId, String nome, String matricula,
        String email, TipoMatricula tipo) {
}
