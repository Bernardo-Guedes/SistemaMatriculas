package com.universidade.matriculas.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.ProfessorRequest;
import com.universidade.matriculas.dto.ProfessorResponse;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Professor;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.ProfessorRepository;
import com.universidade.matriculas.repository.SessaoTokenRepository;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository, DisciplinaRepository disciplinaRepository,
            SessaoTokenRepository sessaoTokenRepository, UsuarioService usuarioService,
            PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<ProfessorResponse> listar() {
        return professorRepository.findAll().stream()
                .sorted(Comparator.comparing(Professor::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(ProfessorResponse::de)
                .toList();
    }

    public ProfessorResponse buscar(String id) {
        return ProfessorResponse.de(buscarEntidade(id));
    }

    public ProfessorResponse criar(ProfessorRequest request) {
        if (request.senha() == null || request.senha().isBlank()) {
            throw new RegraNegocioException("A senha é obrigatória no cadastro");
        }
        usuarioService.garantirLoginDisponivel(request.login(), null);
        Professor professor = new Professor(request.nome().trim(), request.email(), request.login().trim(),
                passwordEncoder.encode(request.senha()), request.departamento());
        return ProfessorResponse.de(professorRepository.save(professor));
    }

    public ProfessorResponse atualizar(String id, ProfessorRequest request) {
        Professor professor = buscarEntidade(id);
        usuarioService.garantirLoginDisponivel(request.login(), id);
        professor.setNome(request.nome().trim());
        professor.setEmail(request.email());
        professor.setLogin(request.login().trim());
        professor.setDepartamento(request.departamento());
        if (request.senha() != null && !request.senha().isBlank()) {
            professor.setSenha(passwordEncoder.encode(request.senha()));
        }
        return ProfessorResponse.de(professorRepository.save(professor));
    }

    public void excluir(String id) {
        Professor professor = buscarEntidade(id);
        if (!disciplinaRepository.findByProfessorId(id).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir um professor que leciona disciplinas");
        }
        sessaoTokenRepository.deleteByUsuarioId(id);
        professorRepository.delete(professor);
    }

    private Professor buscarEntidade(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor", id));
    }
}
