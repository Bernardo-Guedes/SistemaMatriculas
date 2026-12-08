package com.universidade.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.StatusPeriodo;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {

    Optional<Curriculo> findFirstByPeriodoMatriculaStatus(StatusPeriodo status);

    List<Curriculo> findAllByOrderBySemestreDesc();

    boolean existsBySemestre(String semestre);

    List<Curriculo> findByDisciplinaIdsContaining(String disciplinaId);
}
