package com.universidade.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Disciplina ofertada. Regras:
 * - máximo de 60 alunos: ao atingir, as inscrições são encerradas (status LOTADA);
 * - mínimo de 3 alunos ao final do período: senão a disciplina é CANCELADA, caso contrário fica ATIVA.
 */
@Document(collection = "disciplinas")
public class Disciplina {

    public static final int MIN_ALUNOS = 3;
    public static final int MAX_ALUNOS = 60;

    @Id
    private String id;
    private String codigo;
    private String nome;
    private int creditos;
    private double valor;
    private String cursoId;
    private String professorId;
    private StatusDisciplina status = StatusDisciplina.ABERTA;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, int creditos, double valor, String cursoId, String professorId) {
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.valor = valor;
        this.cursoId = cursoId;
        this.professorId = professorId;
    }

    public boolean aceitaInscricoes() {
        return status == StatusDisciplina.ABERTA;
    }

    /** Atualiza o status durante o período de matrículas conforme o número de inscritos. */
    public void atualizarLotacao(long inscritos) {
        if (status == StatusDisciplina.ABERTA && inscritos >= MAX_ALUNOS) {
            status = StatusDisciplina.LOTADA;
        } else if (status == StatusDisciplina.LOTADA && inscritos < MAX_ALUNOS) {
            status = StatusDisciplina.ABERTA;
        }
    }

    /** Decide, ao final do período, se a disciplina vai ocorrer no semestre seguinte. */
    public void encerrarPeriodo(long inscritos) {
        status = inscritos >= MIN_ALUNOS ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }

    public void reabrirInscricoes() {
        status = StatusDisciplina.ABERTA;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }
}
