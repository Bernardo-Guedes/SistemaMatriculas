package com.universidade.matriculas.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.MatriculaRequest;
import com.universidade.matriculas.dto.MatriculaResponse;
import com.universidade.matriculas.exception.AcessoNegadoException;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.Matricula;
import com.universidade.matriculas.model.Professor;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.model.StatusPeriodo;
import com.universidade.matriculas.model.TipoMatricula;
import com.universidade.matriculas.repository.CurriculoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.MatriculaRepository;
import com.universidade.matriculas.repository.ProfessorRepository;

/** Regras de matrícula e cancelamento do aluno. */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final DisciplinaService disciplinaService;
    private final SistemaCobranca sistemaCobranca;

    public MatriculaService(MatriculaRepository matriculaRepository, CurriculoRepository curriculoRepository,
            DisciplinaRepository disciplinaRepository, ProfessorRepository professorRepository,
            DisciplinaService disciplinaService, SistemaCobranca sistemaCobranca) {
        this.matriculaRepository = matriculaRepository;
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.disciplinaService = disciplinaService;
        this.sistemaCobranca = sistemaCobranca;
    }

    /**
     * Matricula o aluno em uma disciplina do currículo vigente. Regras:
     * período aberto; disciplina ofertada e com inscrições abertas; sem duplicidade;
     * até 4 obrigatórias e 2 optativas; no máximo 60 alunos por disciplina.
     */
    public MatriculaResponse matricular(String alunoId, MatriculaRequest request) {
        Curriculo curriculo = curriculoComPeriodoAberto();
        String curriculoId = curriculo.getId();

        if (!curriculo.ofertaDisciplina(request.disciplinaId())) {
            throw new RegraNegocioException("Esta disciplina não faz parte do currículo de " + curriculo.getSemestre());
        }
        Disciplina disciplina = disciplinaService.buscarEntidade(request.disciplinaId());

        if (matriculaRepository.existsByAlunoIdAndDisciplinaIdAndCurriculoIdAndStatus(alunoId, disciplina.getId(),
                curriculoId, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Você já está matriculado em " + disciplina.getNome());
        }

        long jaMatriculadas = matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus(alunoId, curriculoId,
                request.tipo(), StatusMatricula.ATIVA);
        int limite = request.tipo() == TipoMatricula.OBRIGATORIA ? Matricula.MAX_OBRIGATORIAS : Matricula.MAX_OPTATIVAS;
        if (jaMatriculadas >= limite) {
            String tipo = request.tipo() == TipoMatricula.OBRIGATORIA ? "obrigatórias (1ª opção)" : "optativas";
            throw new RegraNegocioException("Limite de " + limite + " disciplinas " + tipo + " atingido");
        }

        long inscritos = disciplinaService.contarInscritos(disciplina.getId(), curriculoId);
        disciplina.atualizarLotacao(inscritos);
        if (!disciplina.aceitaInscricoes()) {
            disciplinaRepository.save(disciplina);
            throw new RegraNegocioException("As inscrições para " + disciplina.getNome() + " estão encerradas");
        }

        Matricula matricula = matriculaRepository.save(
                new Matricula(alunoId, disciplina.getId(), curriculoId, curriculo.getSemestre(), request.tipo()));

        disciplina.atualizarLotacao(inscritos + 1);
        disciplinaRepository.save(disciplina);

        sistemaCobranca.notificarMatricula(alunoId, curriculoId);
        return paraResponse(matricula, disciplina);
    }

    /** Cancela uma matrícula do próprio aluno, desde que o período ainda esteja aberto. */
    public MatriculaResponse cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula", matriculaId));
        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new AcessoNegadoException("Matrícula de outro aluno");
        }
        if (!matricula.estaAtiva()) {
            throw new RegraNegocioException("Esta matrícula não está ativa");
        }
        Curriculo curriculo = curriculoRepository.findById(matricula.getCurriculoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", matricula.getCurriculoId()));
        if (!curriculo.getPeriodoMatricula().estaAberto(LocalDate.now())) {
            throw new RegraNegocioException("O período de matrículas está fechado; não é possível cancelar");
        }

        matricula.cancelar();
        matriculaRepository.save(matricula);

        Disciplina disciplina = disciplinaService.buscarEntidade(matricula.getDisciplinaId());
        disciplina.atualizarLotacao(disciplinaService.contarInscritos(disciplina.getId(), curriculo.getId()));
        disciplinaRepository.save(disciplina);

        sistemaCobranca.notificarMatricula(alunoId, curriculo.getId());
        return paraResponse(matricula, disciplina);
    }

    public List<MatriculaResponse> listarDoAluno(String alunoId) {
        return matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(alunoId).stream()
                .map(m -> paraResponse(m, disciplinaRepository.findById(m.getDisciplinaId()).orElse(null)))
                .toList();
    }

    private Curriculo curriculoComPeriodoAberto() {
        Curriculo curriculo = curriculoRepository.findFirstByPeriodoMatriculaStatus(StatusPeriodo.ABERTO)
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrículas aberto"));
        if (!curriculo.getPeriodoMatricula().estaAberto(LocalDate.now())) {
            throw new RegraNegocioException("Fora das datas do período de matrículas ("
                    + curriculo.getPeriodoMatricula().getDataInicio() + " a "
                    + curriculo.getPeriodoMatricula().getDataFim() + ")");
        }
        return curriculo;
    }

    private MatriculaResponse paraResponse(Matricula m, Disciplina d) {
        String professorNome = d == null || d.getProfessorId() == null ? null
                : professorRepository.findById(d.getProfessorId()).map(Professor::getNome).orElse(null);
        return new MatriculaResponse(m.getId(), m.getCurriculoId(), m.getSemestre(), m.getDisciplinaId(),
                d == null ? null : d.getCodigo(), d == null ? "(disciplina removida)" : d.getNome(),
                d == null ? null : d.getStatus(), professorNome, m.getTipo(), m.getStatus(), m.getDataMatricula());
    }
}
