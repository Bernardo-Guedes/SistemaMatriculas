package com.universidade.matriculas.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.CurriculoRequest;
import com.universidade.matriculas.dto.CurriculoResponse;
import com.universidade.matriculas.dto.DisciplinaResponse;
import com.universidade.matriculas.dto.EncerramentoPeriodoResponse;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.Matricula;
import com.universidade.matriculas.model.PeriodoMatricula;
import com.universidade.matriculas.model.StatusDisciplina;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.model.StatusPeriodo;
import com.universidade.matriculas.repository.CurriculoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.MatriculaRepository;

/** A secretaria gera o currículo de cada semestre e controla o período de matrículas. */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final DisciplinaService disciplinaService;
    private final SistemaCobranca sistemaCobranca;

    public CurriculoService(CurriculoRepository curriculoRepository, DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository, DisciplinaService disciplinaService,
            SistemaCobranca sistemaCobranca) {
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.disciplinaService = disciplinaService;
        this.sistemaCobranca = sistemaCobranca;
    }

    public List<CurriculoResponse> listar() {
        return curriculoRepository.findAllByOrderBySemestreDesc().stream().map(this::paraResponse).toList();
    }

    public CurriculoResponse buscar(String id) {
        return paraResponse(buscarEntidade(id));
    }

    /** Currículo com período de matrículas aberto (usado pela tela de matrícula do aluno). */
    public Optional<CurriculoResponse> buscarVigente() {
        return curriculoRepository.findFirstByPeriodoMatriculaStatus(StatusPeriodo.ABERTO).map(this::paraResponse);
    }

    public CurriculoResponse gerar(CurriculoRequest request) {
        String semestre = request.semestre().trim();
        if (curriculoRepository.existsBySemestre(semestre)) {
            throw new RegraNegocioException("Já existe currículo para o semestre " + semestre);
        }
        validarDatas(request.dataInicio(), request.dataFim());
        List<String> disciplinaIds = validarDisciplinas(request.disciplinaIds());
        Curriculo curriculo = new Curriculo(semestre, disciplinaIds,
                new PeriodoMatricula(request.dataInicio(), request.dataFim()));
        return paraResponse(curriculoRepository.save(curriculo));
    }

    public CurriculoResponse atualizar(String id, CurriculoRequest request) {
        Curriculo curriculo = buscarEntidade(id);
        if (curriculo.getPeriodoMatricula().getStatus() != StatusPeriodo.PLANEJADO) {
            throw new RegraNegocioException("Só é possível editar currículos cujo período ainda não foi aberto");
        }
        String semestre = request.semestre().trim();
        if (!curriculo.getSemestre().equals(semestre) && curriculoRepository.existsBySemestre(semestre)) {
            throw new RegraNegocioException("Já existe currículo para o semestre " + semestre);
        }
        validarDatas(request.dataInicio(), request.dataFim());
        curriculo.setSemestre(semestre);
        curriculo.setDisciplinaIds(validarDisciplinas(request.disciplinaIds()));
        curriculo.getPeriodoMatricula().setDataInicio(request.dataInicio());
        curriculo.getPeriodoMatricula().setDataFim(request.dataFim());
        return paraResponse(curriculoRepository.save(curriculo));
    }

    public void excluir(String id) {
        Curriculo curriculo = buscarEntidade(id);
        if (curriculo.getPeriodoMatricula().getStatus() != StatusPeriodo.PLANEJADO) {
            throw new RegraNegocioException("Só é possível excluir currículos cujo período ainda não foi aberto");
        }
        curriculoRepository.delete(curriculo);
    }

    /** Abre o período: as disciplinas do currículo passam a aceitar inscrições. */
    public CurriculoResponse abrirPeriodo(String id) {
        Curriculo curriculo = buscarEntidade(id);
        if (curriculo.getPeriodoMatricula().getStatus() != StatusPeriodo.PLANEJADO) {
            throw new RegraNegocioException("O período deste currículo já foi aberto anteriormente");
        }
        curriculoRepository.findFirstByPeriodoMatriculaStatus(StatusPeriodo.ABERTO).ifPresent(outro -> {
            throw new RegraNegocioException("Já existe um período aberto (" + outro.getSemestre()
                    + "). Encerre-o antes de abrir outro");
        });
        List<Disciplina> disciplinas = disciplinaRepository.findAllById(curriculo.getDisciplinaIds());
        disciplinas.forEach(Disciplina::reabrirInscricoes);
        disciplinaRepository.saveAll(disciplinas);

        curriculo.getPeriodoMatricula().abrir();
        return paraResponse(curriculoRepository.save(curriculo));
    }

    /**
     * Encerra o período: disciplinas com pelo menos 3 inscritos ficam ATIVAS e as demais são CANCELADAS.
     * Matrículas em disciplinas canceladas são marcadas e o sistema de cobranças é notificado novamente.
     */
    public EncerramentoPeriodoResponse encerrarPeriodo(String id) {
        Curriculo curriculo = buscarEntidade(id);
        if (curriculo.getPeriodoMatricula().getStatus() != StatusPeriodo.ABERTO) {
            throw new RegraNegocioException("O período deste currículo não está aberto");
        }

        List<String> ativas = new ArrayList<>();
        List<String> canceladas = new ArrayList<>();
        Set<String> alunosAfetados = new HashSet<>();

        for (Disciplina disciplina : disciplinaRepository.findAllById(curriculo.getDisciplinaIds())) {
            long inscritos = disciplinaService.contarInscritos(disciplina.getId(), id);
            disciplina.encerrarPeriodo(inscritos);
            disciplinaRepository.save(disciplina);

            if (disciplina.getStatus() == StatusDisciplina.ATIVA) {
                ativas.add(disciplina.getCodigo() + " - " + disciplina.getNome());
            } else {
                canceladas.add(disciplina.getCodigo() + " - " + disciplina.getNome());
                List<Matricula> afetadas = matriculaRepository
                        .findByDisciplinaIdAndCurriculoIdAndStatus(disciplina.getId(), id, StatusMatricula.ATIVA);
                afetadas.forEach(Matricula::marcarDisciplinaCancelada);
                matriculaRepository.saveAll(afetadas);
                afetadas.forEach(m -> alunosAfetados.add(m.getAlunoId()));
            }
        }

        curriculo.getPeriodoMatricula().encerrar();
        curriculoRepository.save(curriculo);
        alunosAfetados.forEach(alunoId -> sistemaCobranca.notificarMatricula(alunoId, id));

        return new EncerramentoPeriodoResponse(curriculo.getSemestre(), ativas, canceladas);
    }

    Curriculo buscarEntidade(String id) {
        return curriculoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", id));
    }

    private CurriculoResponse paraResponse(Curriculo c) {
        PeriodoMatricula p = c.getPeriodoMatricula();
        List<DisciplinaResponse> disciplinas = disciplinaRepository.findAllById(c.getDisciplinaIds()).stream()
                .sorted(Comparator.comparing(Disciplina::getCodigo, String.CASE_INSENSITIVE_ORDER))
                .map(d -> disciplinaService.paraResponse(d, disciplinaService.contarInscritos(d.getId(), c.getId())))
                .toList();
        return new CurriculoResponse(c.getId(), c.getSemestre(), p.getDataInicio(), p.getDataFim(), p.getStatus(),
                p.estaAberto(LocalDate.now()), disciplinas);
    }

    private List<String> validarDisciplinas(List<String> ids) {
        List<String> unicos = new ArrayList<>(new LinkedHashSet<>(ids));
        for (String disciplinaId : unicos) {
            if (!disciplinaRepository.existsById(disciplinaId)) {
                throw new RecursoNaoEncontradoException("Disciplina", disciplinaId);
            }
        }
        return unicos;
    }

    private static void validarDatas(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("A data de fim do período deve ser igual ou posterior à data de início");
        }
    }
}
