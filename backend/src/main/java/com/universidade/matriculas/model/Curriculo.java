package com.universidade.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Currículo gerado pela secretaria para um semestre: disciplinas ofertadas + período de matrículas. */
@Document(collection = "curriculos")
public class Curriculo {

    @Id
    private String id;
    private String semestre;
    private List<String> disciplinaIds = new ArrayList<>();
    private PeriodoMatricula periodoMatricula;

    public Curriculo() {
    }

    public Curriculo(String semestre, List<String> disciplinaIds, PeriodoMatricula periodoMatricula) {
        this.semestre = semestre;
        setDisciplinaIds(disciplinaIds);
        this.periodoMatricula = periodoMatricula;
    }

    public boolean ofertaDisciplina(String disciplinaId) {
        return disciplinaIds.contains(disciplinaId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) {
        this.disciplinaIds = disciplinaIds != null ? new ArrayList<>(disciplinaIds) : new ArrayList<>();
    }
    public PeriodoMatricula getPeriodoMatricula() { return periodoMatricula; }
    public void setPeriodoMatricula(PeriodoMatricula periodoMatricula) { this.periodoMatricula = periodoMatricula; }
}
