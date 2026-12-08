package com.universidade.matriculas.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.LoginRequest;
import com.universidade.matriculas.dto.LoginResponse;
import com.universidade.matriculas.dto.UsuarioResponse;
import com.universidade.matriculas.exception.CredenciaisInvalidasException;
import com.universidade.matriculas.model.SessaoToken;
import com.universidade.matriculas.model.Usuario;
import com.universidade.matriculas.repository.SessaoTokenRepository;
import com.universidade.matriculas.security.UsuarioAutenticado;

/** Valida login e senha, emite tokens de sessão e resolve o usuário a partir de um token. */
@Service
public class AutenticacaoService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioService usuarioService;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final Duration validade;

    public AutenticacaoService(UsuarioService usuarioService, SessaoTokenRepository sessaoTokenRepository,
            PasswordEncoder passwordEncoder, @Value("${app.auth.token-validade-horas:8}") long validadeHoras) {
        this.usuarioService = usuarioService;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.validade = Duration.ofHours(validadeHoras);
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioService.buscarPorLogin(request.login().trim())
                .filter(u -> passwordEncoder.matches(request.senha(), u.getSenha()))
                .orElseThrow(CredenciaisInvalidasException::new);

        Instant expiraEm = Instant.now().plus(validade);
        SessaoToken sessao = new SessaoToken(gerarToken(), usuario.getId(), usuario.getPerfil(), expiraEm);
        sessaoTokenRepository.save(sessao);
        return new LoginResponse(sessao.getToken(), expiraEm, UsuarioResponse.de(usuario));
    }

    public Optional<UsuarioAutenticado> autenticarPorToken(String token) {
        Optional<SessaoToken> sessao = sessaoTokenRepository.findByToken(token);
        if (sessao.isEmpty()) {
            return Optional.empty();
        }
        if (sessao.get().expirado()) {
            sessaoTokenRepository.delete(sessao.get());
            return Optional.empty();
        }
        return usuarioService.buscarPorIdEPerfil(sessao.get().getUsuarioId(), sessao.get().getPerfil())
                .map(UsuarioAutenticado::de);
    }

    public UsuarioResponse usuarioAtual(UsuarioAutenticado autenticado) {
        return usuarioService.buscarPorIdEPerfil(autenticado.id(), autenticado.perfil())
                .map(UsuarioResponse::de)
                .orElseThrow(CredenciaisInvalidasException::new);
    }

    public void logout(String token) {
        sessaoTokenRepository.deleteByToken(token);
    }

    private static String gerarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
