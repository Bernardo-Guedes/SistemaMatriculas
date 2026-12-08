package com.universidade.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findByProfessorId(String professorId);

    List<Disciplina> findByCursoId(String cursoId);

    boolean existsByCodigo(String codigo);
}
