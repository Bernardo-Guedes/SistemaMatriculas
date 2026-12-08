package com.universidade.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.Curso;

public interface CursoRepository extends MongoRepository<Curso, String> {
}
