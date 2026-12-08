package com.universidade.matriculas.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.CobrancaResponse;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.model.Cobranca;
import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.ItemCobranca;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.repository.CobrancaRepository;
import com.universidade.matriculas.repository.CurriculoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.MatriculaRepository;

/**
 * Implementação simulada do sistema de cobranças: ao ser notificada, recalcula e grava
 * na coleção "cobrancas" o que o aluno deve pagar no semestre.
 */
@Service
public class SistemaCobrancaService implements SistemaCobranca {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancaService.class);

    private final CobrancaRepository cobrancaRepository;
    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;

    public SistemaCobrancaService(CobrancaRepository cobrancaRepository, MatriculaRepository matriculaRepository,
            DisciplinaRepository disciplinaRepository, CurriculoRepository curriculoRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
    }

    @Override
    public void notificarMatricula(String alunoId, String curriculoId) {
        Curriculo curriculo = curriculoRepository.findById(curriculoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", curriculoId));

        List<ItemCobranca> itens = matriculaRepository
                .findByAlunoIdAndCurriculoIdAndStatus(alunoId, curriculoId, StatusMatricula.ATIVA).stream()
                .flatMap(m -> disciplinaRepository.findById(m.getDisciplinaId()).stream())
                .map(d -> new ItemCobranca(d.getId(), d.getCodigo(), d.getNome(), d.getValor()))
                .toList();

        Cobranca cobranca = cobrancaRepository.findByAlunoIdAndSemestre(alunoId, curriculo.getSemestre())
                .orElseGet(() -> new Cobranca(alunoId, curriculo.getSemestre()));
        cobranca.substituirItens(itens);
        cobrancaRepository.save(cobranca);

        log.info("[Sistema de Cobranças] Notificado: aluno={} semestre={} disciplinas={} total=R$ {}",
                alunoId, curriculo.getSemestre(), itens.size(), String.format("%.2f", cobranca.getValorTotal()));
    }

    public List<CobrancaResponse> listarDoAluno(String alunoId) {
        return cobrancaRepository.findByAlunoIdOrderBySemestreDesc(alunoId).stream()
                .map(CobrancaResponse::de)
                .toList();
    }
}
