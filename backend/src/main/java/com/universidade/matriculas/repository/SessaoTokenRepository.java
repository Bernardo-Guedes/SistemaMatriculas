package com.universidade.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.universidade.matriculas.model.SessaoToken;

public interface SessaoTokenRepository extends MongoRepository<SessaoToken, String> {

    Optional<SessaoToken> findByToken(String token);

    void deleteByToken(String token);

    void deleteByUsuarioId(String usuarioId);
}
