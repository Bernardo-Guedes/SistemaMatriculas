package com.universidade.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

/** Funcionário da secretaria: gera currículos e mantém disciplinas, professores e alunos. */
@Document(collection = "secretarios")
public class Secretario extends Usuario {

    public Secretario() {
    }

    public Secretario(String nome, String email, String login, String senha) {
        super(nome, email, login, senha);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.SECRETARIA;
    }
}
