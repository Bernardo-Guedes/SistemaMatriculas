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

import com.universidade.matriculas.dto.DisciplinaResponse;
import com.universidade.matriculas.dto.ProfessorRequest;
import com.universidade.matriculas.dto.ProfessorResponse;
import com.universidade.matriculas.security.UsuarioAutenticado;
import com.universidade.matriculas.service.DisciplinaService;
import com.universidade.matriculas.service.ProfessorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService professorService;
    private final DisciplinaService disciplinaService;

    public ProfessorController(ProfessorService professorService, DisciplinaService disciplinaService) {
        this.professorService = professorService;
        this.disciplinaService = disciplinaService;
    }

    /** Disciplinas do professor logado em um currículo (semestre), com número de inscritos. */
    @GetMapping("/me/disciplinas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<DisciplinaResponse> minhasDisciplinas(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam String curriculoId) {
        return disciplinaService.listarDoProfessor(usuario.id(), curriculoId);
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<ProfessorResponse> listar() {
        return professorService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ProfessorResponse buscar(@PathVariable String id) {
        return professorService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public ProfessorResponse criar(@Valid @RequestBody ProfessorRequest request) {
        return professorService.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ProfessorResponse atualizar(@PathVariable String id, @Valid @RequestBody ProfessorRequest request) {
        return professorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void excluir(@PathVariable String id) {
        professorService.excluir(id);
    }
}
