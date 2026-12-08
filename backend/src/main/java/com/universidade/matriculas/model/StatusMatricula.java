package com.universidade.matriculas.model;

public enum StatusMatricula {
    ATIVA,
    /** Cancelada pelo próprio aluno durante o período. */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de alunos e foi cancelada. */
    DISCIPLINA_CANCELADA
}
