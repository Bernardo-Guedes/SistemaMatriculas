package com.universidade.matriculas.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.AlunoMatriculadoResponse;
import com.universidade.matriculas.dto.DisciplinaRequest;
import com.universidade.matriculas.dto.DisciplinaResponse;
import com.universidade.matriculas.exception.AcessoNegadoException;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.Curso;
import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.Perfil;
import com.universidade.matriculas.model.Professor;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.repository.AlunoRepository;
import com.universidade.matriculas.repository.CurriculoRepository;
import com.universidade.matriculas.repository.CursoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.MatriculaRepository;
import com.universidade.matriculas.repository.ProfessorRepository;
import com.universidade.matriculas.security.UsuarioAutenticado;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final ProfessorRepository professorRepository;
    private final CurriculoRepository curriculoRepository;
    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
            ProfessorRepository professorRepository, CurriculoRepository curriculoRepository,
            MatriculaRepository matriculaRepository, AlunoRepository alunoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.professorRepository = professorRepository;
        this.curriculoRepository = curriculoRepository;
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
    }

    // ---------------------------------------------------------------- CRUD (secretaria)

    public List<DisciplinaResponse> listar() {
        return disciplinaRepository.findAll().stream()
                .sorted(Comparator.comparing(Disciplina::getCodigo, String.CASE_INSENSITIVE_ORDER))
                .map(d -> paraResponse(d, null))
                .toList();
    }

    public DisciplinaResponse buscar(String id) {
        return paraResponse(buscarEntidade(id), null);
    }

    public DisciplinaResponse criar(DisciplinaRequest request) {
        if (disciplinaRepository.existsByCodigo(request.codigo().trim())) {
            throw new RegraNegocioException("Já existe disciplina com o código " + request.codigo());
        }
        Curso curso = buscarCurso(request.cursoId());
        validarProfessor(request.professorId());
        Disciplina disciplina = disciplinaRepository.save(new Disciplina(request.codigo().trim(),
                request.nome().trim(), request.creditos(), request.valor(), curso.getId(),
                vazioParaNull(request.professorId())));
        curso.adicionarDisciplina(disciplina.getId());
        cursoRepository.save(curso);
        return paraResponse(disciplina, null);
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest request) {
        Disciplina disciplina = buscarEntidade(id);
        if (!disciplina.getCodigo().equalsIgnoreCase(request.codigo().trim())
                && disciplinaRepository.existsByCodigo(request.codigo().trim())) {
            throw new RegraNegocioException("Já existe disciplina com o código " + request.codigo());
        }
        validarProfessor(request.professorId());
        if (!Objects.equals(disciplina.getCursoId(), request.cursoId())) {
            Curso novoCurso = buscarCurso(request.cursoId());
            cursoRepository.findById(disciplina.getCursoId()).ifPresent(antigo -> {
                antigo.removerDisciplina(id);
                cursoRepository.save(antigo);
            });
            novoCurso.adicionarDisciplina(id);
            cursoRepository.save(novoCurso);
        }
        disciplina.setCodigo(request.codigo().trim());
        disciplina.setNome(request.nome().trim());
        disciplina.setCreditos(request.creditos());
        disciplina.setValor(request.valor());
        disciplina.setCursoId(request.cursoId());
        disciplina.setProfessorId(vazioParaNull(request.professorId()));
        return paraResponse(disciplinaRepository.save(disciplina), null);
    }

    public void excluir(String id) {
        Disciplina disciplina = buscarEntidade(id);
        if (matriculaRepository.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("Não é possível excluir uma disciplina que já teve matrículas");
        }
        if (!curriculoRepository.findByDisciplinaIdsContaining(id).isEmpty()) {
            throw new RegraNegocioException("A disciplina faz parte de um currículo; remova-a do currículo antes");
        }
        cursoRepository.findById(disciplina.getCursoId()).ifPresent(curso -> {
            curso.removerDisciplina(id);
            cursoRepository.save(curso);
        });
        disciplinaRepository.delete(disciplina);
    }

    // ---------------------------------------------------------------- Professor

    /** Disciplinas lecionadas pelo professor dentro de um currículo, com o número de inscritos. */
    public List<DisciplinaResponse> listarDoProfessor(String professorId, String curriculoId) {
        Curriculo curriculo = buscarCurriculo(curriculoId);
        return disciplinaRepository.findByProfessorId(professorId).stream()
                .filter(d -> curriculo.ofertaDisciplina(d.getId()))
                .sorted(Comparator.comparing(Disciplina::getCodigo, String.CASE_INSENSITIVE_ORDER))
                .map(d -> paraResponse(d, contarInscritos(d.getId(), curriculoId)))
                .toList();
    }

    /** Alunos matriculados na disciplina em um currículo. Professor só vê as próprias disciplinas. */
    public List<AlunoMatriculadoResponse> listarAlunosMatriculados(String disciplinaId, String curriculoId,
            UsuarioAutenticado usuario) {
        Disciplina disciplina = buscarEntidade(disciplinaId);
        buscarCurriculo(curriculoId);
        if (usuario.perfil() == Perfil.PROFESSOR && !usuario.id().equals(disciplina.getProfessorId())) {
            throw new AcessoNegadoException("Disciplina de outro professor");
        }
        return matriculaRepository
                .findByDisciplinaIdAndCurriculoIdAndStatus(disciplinaId, curriculoId, StatusMatricula.ATIVA)
                .stream()
                .flatMap(m -> alunoRepository.findById(m.getAlunoId()).stream()
                        .map(a -> new AlunoMatriculadoResponse(m.getId(), a.getId(), a.getNome(), a.getMatricula(),
                                a.getEmail(), m.getTipo())))
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ---------------------------------------------------------------- Auxiliares

    public long contarInscritos(String disciplinaId, String curriculoId) {
        return matriculaRepository.countByDisciplinaIdAndCurriculoIdAndStatus(disciplinaId, curriculoId,
                StatusMatricula.ATIVA);
    }

    public DisciplinaResponse paraResponse(Disciplina d, Long inscritos) {
        String cursoNome = d.getCursoId() == null ? null
                : cursoRepository.findById(d.getCursoId()).map(Curso::getNome).orElse(null);
        String professorNome = d.getProfessorId() == null ? null
                : professorRepository.findById(d.getProfessorId()).map(Professor::getNome).orElse(null);
        return DisciplinaResponse.de(d, cursoNome, professorNome, inscritos);
    }

    Disciplina buscarEntidade(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina", id));
    }

    private Curriculo buscarCurriculo(String id) {
        return curriculoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", id));
    }

    private Curso buscarCurso(String id) {
        return cursoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso", id));
    }

    private void validarProfessor(String professorId) {
        if (professorId != null && !professorId.isBlank() && !professorRepository.existsById(professorId)) {
            throw new RecursoNaoEncontradoException("Professor", professorId);
        }
    }

    private static String vazioParaNull(String valor) {
        return valor == null || valor.isBlank() ? null : valor;
    }
}
