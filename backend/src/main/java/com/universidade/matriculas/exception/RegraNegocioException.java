package com.universidade.matriculas.exception;

/** Violação de uma regra de negócio (ex.: disciplina lotada, limite de matrículas atingido). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
