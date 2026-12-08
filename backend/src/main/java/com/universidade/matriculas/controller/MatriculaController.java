package com.universidade.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.universidade.matriculas.dto.MatriculaRequest;
import com.universidade.matriculas.dto.MatriculaResponse;
import com.universidade.matriculas.security.UsuarioAutenticado;
import com.universidade.matriculas.service.MatriculaService;

import jakarta.validation.Valid;

/** Matrículas do aluno logado. */
@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @GetMapping("/minhas")
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return matriculaService.listarDoAluno(usuario.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody MatriculaRequest request) {
        return matriculaService.matricular(usuario.id(), request);
    }

    @PatchMapping("/{id}/cancelar")
    public MatriculaResponse cancelar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable String id) {
        return matriculaService.cancelar(usuario.id(), id);
    }
}
