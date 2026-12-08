package com.universidade.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Cobranca;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {

    Optional<Cobranca> findByAlunoIdAndSemestre(String alunoId, String semestre);

    List<Cobranca> findByAlunoIdOrderBySemestreDesc(String alunoId);
}
