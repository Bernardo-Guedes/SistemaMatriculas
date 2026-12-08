package com.universidade.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.universidade.matriculas.dto.CursoRequest;
import com.universidade.matriculas.dto.CursoResponse;
import com.universidade.matriculas.exception.RecursoNaoEncontradoException;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.Curso;
import com.universidade.matriculas.repository.AlunoRepository;
import com.universidade.matriculas.repository.CursoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
            AlunoRepository alunoRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream().map(CursoResponse::de).toList();
    }

    public CursoResponse buscar(String id) {
        return CursoResponse.de(buscarEntidade(id));
    }

    public CursoResponse criar(CursoRequest request) {
        return CursoResponse.de(cursoRepository.save(new Curso(request.nome().trim(), request.creditos())));
    }

    public CursoResponse atualizar(String id, CursoRequest request) {
        Curso curso = buscarEntidade(id);
        curso.setNome(request.nome().trim());
        curso.setCreditos(request.creditos());
        return CursoResponse.de(cursoRepository.save(curso));
    }

    public void excluir(String id) {
        Curso curso = buscarEntidade(id);
        if (!disciplinaRepository.findByCursoId(id).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir um curso que possui disciplinas");
        }
        if (alunoRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("Não é possível excluir um curso que possui alunos");
        }
        cursoRepository.delete(curso);
    }

    Curso buscarEntidade(String id) {
        return cursoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso", id));
    }
}
