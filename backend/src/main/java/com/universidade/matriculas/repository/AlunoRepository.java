package com.universidade.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Aluno;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByMatricula(String matricula);

    boolean existsByCursoId(String cursoId);
}
