package com.universidade.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.universidade.matriculas.dto.AlunoMatriculadoResponse;
import com.universidade.matriculas.dto.DisciplinaRequest;
import com.universidade.matriculas.dto.DisciplinaResponse;
import com.universidade.matriculas.security.UsuarioAutenticado;
import com.universidade.matriculas.service.DisciplinaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return disciplinaService.listar();
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable String id) {
        return disciplinaService.buscar(id);
    }

    /** Alunos matriculados na disciplina em um currículo (professor da disciplina ou secretaria). */
    @GetMapping("/{id}/alunos")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'SECRETARIA')")
    public List<AlunoMatriculadoResponse> alunos(@PathVariable String id, @RequestParam String curriculoId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return disciplinaService.listarAlunosMatriculados(id, curriculoId, usuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest request) {
        return disciplinaService.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest request) {
        return disciplinaService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void excluir(@PathVariable String id) {
        disciplinaService.excluir(id);
    }
}
