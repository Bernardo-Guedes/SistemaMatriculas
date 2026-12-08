package com.universidade.matriculas.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Perfil;
import com.universidade.matriculas.model.Usuario;
import com.universidade.matriculas.repository.AlunoRepository;
import com.universidade.matriculas.repository.ProfessorRepository;
import com.universidade.matriculas.repository.SecretarioRepository;

/** Operações comuns aos três tipos de usuário (alunos, professores e secretaria). */
@Service
public class UsuarioService {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final SecretarioRepository secretarioRepository;

    public UsuarioService(AlunoRepository alunoRepository, ProfessorRepository professorRepository,
            SecretarioRepository secretarioRepository) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.secretarioRepository = secretarioRepository;
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        Optional<Usuario> usuario = alunoRepository.findByLogin(login).map(Usuario.class::cast);
        if (usuario.isEmpty()) {
            usuario = professorRepository.findByLogin(login).map(Usuario.class::cast);
        }
        if (usuario.isEmpty()) {
            usuario = secretarioRepository.findByLogin(login).map(Usuario.class::cast);
        }
        return usuario;
    }

    public Optional<Usuario> buscarPorIdEPerfil(String id, Perfil perfil) {
        return switch (perfil) {
            case ALUNO -> alunoRepository.findById(id).map(Usuario.class::cast);
            case PROFESSOR -> professorRepository.findById(id).map(Usuario.class::cast);
            case SECRETARIA -> secretarioRepository.findById(id).map(Usuario.class::cast);
        };
    }

    /** Garante que o login é único entre todos os usuários. idAtual = usuário sendo editado (ou null no cadastro). */
    public void garantirLoginDisponivel(String login, String idAtual) {
        buscarPorLogin(login)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("O login '" + login + "' já está em uso");
                });
    }
}
