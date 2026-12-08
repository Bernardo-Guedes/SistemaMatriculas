package com.universidade.matriculas.model;

public enum StatusDisciplina {
    /** Recebendo inscrições durante o período de matrículas. */
    ABERTA,
    /** Atingiu 60 inscritos: inscrições encerradas. */
    LOTADA,
    /** Período encerrado com pelo menos 3 inscritos: vai ocorrer no semestre. */
    ATIVA,
    /** Período encerrado com menos de 3 inscritos: não vai ocorrer. */
    CANCELADA
}
