package com.universidade.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "professores")
public class Professor extends Usuario {

    private String departamento;

    public Professor() {
    }

    public Professor(String nome, String email, String login, String senha, String departamento) {
        super(nome, email, login, senha);
        this.departamento = departamento;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
