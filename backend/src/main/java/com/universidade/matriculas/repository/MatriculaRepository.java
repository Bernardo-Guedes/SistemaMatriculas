package com.universidade.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Matricula;
import com.universidade.matriculas.model.StatusMatricula;
import com.universidade.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    long countByDisciplinaIdAndCurriculoIdAndStatus(String disciplinaId, String curriculoId, StatusMatricula status);

    long countByAlunoIdAndCurriculoIdAndTipoAndStatus(String alunoId, String curriculoId, TipoMatricula tipo,
            StatusMatricula status);

    boolean existsByAlunoIdAndDisciplinaIdAndCurriculoIdAndStatus(String alunoId, String disciplinaId,
            String curriculoId, StatusMatricula status);

    List<Matricula> findByAlunoIdOrderByDataMatriculaDesc(String alunoId);

    List<Matricula> findByAlunoIdAndCurriculoIdAndStatus(String alunoId, String curriculoId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndCurriculoIdAndStatus(String disciplinaId, String curriculoId,
            StatusMatricula status);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByAlunoId(String alunoId);
}
