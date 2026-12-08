package com.universidade.matriculas.service;

/**
 * Fronteira com o sistema de cobranças (sistema externo).
 * O sistema de matrículas notifica a cobrança sempre que as matrículas de um aluno em um semestre mudam,
 * para que o aluno seja cobrado pelas disciplinas daquele semestre.
 * Para trocar por uma integração real (API REST, fila etc.) basta criar outra implementação desta interface.
 */
public interface SistemaCobranca {

    void notificarMatricula(String alunoId, String curriculoId);
}
