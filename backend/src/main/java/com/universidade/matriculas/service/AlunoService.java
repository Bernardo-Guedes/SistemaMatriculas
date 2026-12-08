package com.universidade.matriculas.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.AlunoRequest;
import com.universidade.matriculas.dto.AlunoResponse;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Aluno;
import com.universidade.matriculas.model.Curso;
import com.universidade.matriculas.repository.AlunoRepository;
import com.universidade.matriculas.repository.CursoRepository;
import com.universidade.matriculas.repository.MatriculaRepository;
import com.universidade.matriculas.repository.SessaoTokenRepository;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final SessaoTokenRepository sessaoTokenRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AlunoService(AlunoRepository alunoRepository, CursoRepository cursoRepository,
            MatriculaRepository matriculaRepository, SessaoTokenRepository sessaoTokenRepository,
            UsuarioService usuarioService, PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
        this.sessaoTokenRepository = sessaoTokenRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AlunoResponse> listar() {
        return alunoRepository.findAll().stream()
                .sorted(Comparator.comparing(Aluno::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(this::paraResponse)
                .toList();
    }

    public AlunoResponse buscar(String id) {
        return paraResponse(buscarEntidade(id));
    }

    public AlunoResponse criar(AlunoRequest request) {
        if (request.senha() == null || request.senha().isBlank()) {
            throw new RegraNegocioException("A senha é obrigatória no cadastro");
        }
        usuarioService.garantirLoginDisponivel(request.login(), null);
        if (alunoRepository.existsByMatricula(request.matricula())) {
            throw new RegraNegocioException("Já existe aluno com a matrícula " + request.matricula());
        }
        validarCurso(request.cursoId());
        Aluno aluno = new Aluno(request.nome().trim(), request.email(), request.login().trim(),
                passwordEncoder.encode(request.senha()), request.matricula().trim(), request.cursoId());
        return paraResponse(alunoRepository.save(aluno));
    }

    public AlunoResponse atualizar(String id, AlunoRequest request) {
        Aluno aluno = buscarEntidade(id);
        usuarioService.garantirLoginDisponivel(request.login(), id);
        validarCurso(request.cursoId());
        aluno.setNome(request.nome().trim());
        aluno.setEmail(request.email());
        aluno.setLogin(request.login().trim());
        aluno.setMatricula(request.matricula().trim());
        aluno.setCursoId(request.cursoId());
        if (request.senha() != null && !request.senha().isBlank()) {
            aluno.setSenha(passwordEncoder.encode(request.senha()));
        }
        return paraResponse(alunoRepository.save(aluno));
    }

    public void excluir(String id) {
        Aluno aluno = buscarEntidade(id);
        if (matriculaRepository.existsByAlunoId(id)) {
            throw new RegraNegocioException("Não é possível excluir um aluno com histórico de matrículas");
        }
        sessaoTokenRepository.deleteByUsuarioId(id);
        alunoRepository.delete(aluno);
    }

    private void validarCurso(String cursoId) {
        if (!cursoRepository.existsById(cursoId)) {
            throw new RecursoNaoEncontradoException("Curso", cursoId);
        }
    }

    private Aluno buscarEntidade(String id) {
        return alunoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno", id));
    }

    private AlunoResponse paraResponse(Aluno aluno) {
        String cursoNome = aluno.getCursoId() == null ? null
                : cursoRepository.findById(aluno.getCursoId()).map(Curso::getNome).orElse(null);
        return AlunoResponse.de(aluno, cursoNome);
    }
}
