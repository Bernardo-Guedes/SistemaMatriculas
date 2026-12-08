package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.Perfil;
import com.universidade.matriculas.model.Usuario;

public record UsuarioResponse(String id, String nome, String email, String login, Perfil perfil) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getLogin(), u.getPerfil());
    }
}
