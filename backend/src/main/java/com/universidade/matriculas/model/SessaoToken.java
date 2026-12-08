package com.universidade.matriculas.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Token opaco emitido no login. Enviado pelo front-end no cabeçalho Authorization: Bearer &lt;token&gt;. */
@Document(collection = "sessoes")
public class SessaoToken {

    @Id
    private String id;
    private String token;
    private String usuarioId;
    private Perfil perfil;
    private Instant expiraEm;

    public SessaoToken() {
    }

    public SessaoToken(String token, String usuarioId, Perfil perfil, Instant expiraEm) {
        this.token = token;
        this.usuarioId = usuarioId;
        this.perfil = perfil;
        this.expiraEm = expiraEm;
    }

    public boolean expirado() {
        return Instant.now().isAfter(expiraEm);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public Instant getExpiraEm() { return expiraEm; }
    public void setExpiraEm(Instant expiraEm) { this.expiraEm = expiraEm; }
}
