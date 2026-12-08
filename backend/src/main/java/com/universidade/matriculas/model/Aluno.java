package com.universidade.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "alunos")
public class Aluno extends Usuario {

    private String matricula;
    private String cursoId;

    public Aluno() {
    }

    public Aluno(String nome, String email, String login, String senha, String matricula, String cursoId) {
        super(nome, email, login, senha);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ALUNO;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
