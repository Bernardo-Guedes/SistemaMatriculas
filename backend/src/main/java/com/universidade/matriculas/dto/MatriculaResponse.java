package com.universidade.matriculas.dto;

import java.time.LocalDateTime;

import com.universidade.matriculas.model.StatusDisciplina;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.model.TipoMatricula;

public record MatriculaResponse(String id, String curriculoId, String semestre, String disciplinaId,
        String disciplinaCodigo, String disciplinaNome, StatusDisciplina disciplinaStatus, String professorNome,
        TipoMatricula tipo, StatusMatricula status, LocalDateTime dataMatricula) {
}
