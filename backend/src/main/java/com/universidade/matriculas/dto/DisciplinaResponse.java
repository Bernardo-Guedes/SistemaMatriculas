package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.StatusDisciplina;

/** "inscritos" e "vagas" só vêm preenchidos quando a disciplina é consultada dentro de um currículo. */
public record DisciplinaResponse(String id, String codigo, String nome, int creditos, double valor,
        String cursoId, String cursoNome, String professorId, String professorNome,
        StatusDisciplina status, Long inscritos, Integer vagas) {

    public static DisciplinaResponse de(Disciplina d, String cursoNome, String professorNome, Long inscritos) {
        Integer vagas = inscritos == null ? null : (int) Math.max(0, Disciplina.MAX_ALUNOS - inscritos);
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor(),
                d.getCursoId(), cursoNome, d.getProfessorId(), professorNome, d.getStatus(), inscritos, vagas);
    }
}
