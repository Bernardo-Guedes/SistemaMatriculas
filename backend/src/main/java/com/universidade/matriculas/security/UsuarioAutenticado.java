package com.universidade.matriculas.security;

import com.universidade.matriculas.model.Perfil;
import com.universidade.matriculas.model.Usuario;

/** Principal colocado no SecurityContext após validar o token. Injetado nos controllers com @AuthenticationPrincipal. */
public record UsuarioAutenticado(String id, String nome, String login, Perfil perfil) {

    public static UsuarioAutenticado de(Usuario u) {
        return new UsuarioAutenticado(u.getId(), u.getNome(), u.getLogin(), u.getPerfil());
    }
}
