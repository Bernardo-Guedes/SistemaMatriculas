package com.universidade.matriculas.model;

import org.springframework.data.annotation.Id;

/**
 * Superclasse de todos os usuários do sistema. Todo usuário tem login e senha
 * (armazenada como hash BCrypt) usados na validação do login.
 */
public abstract class Usuario {

    @Id
    private String id;
    private String nome;
    private String email;
    private String login;
    private String senha;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String login, String senha) {
        this.nome = nome;
        this.email = email;
        this.login = login;
        this.senha = senha;
    }

    public abstract Perfil getPerfil();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
