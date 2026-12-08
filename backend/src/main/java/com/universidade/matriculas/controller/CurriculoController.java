package com.universidade.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.universidade.matriculas.dto.CurriculoRequest;
import com.universidade.matriculas.dto.CurriculoResponse;
import com.universidade.matriculas.dto.EncerramentoPeriodoResponse;
import com.universidade.matriculas.service.CurriculoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService curriculoService;

    public CurriculoController(CurriculoService curriculoService) {
        this.curriculoService = curriculoService;
    }

    @GetMapping
    public List<CurriculoResponse> listar() {
        return curriculoService.listar();
    }

    /** Currículo com período de matrículas aberto. 204 se não houver nenhum. */
    @GetMapping("/vigente")
    public ResponseEntity<CurriculoResponse> vigente() {
        return curriculoService.buscarVigente()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    public CurriculoResponse buscar(@PathVariable String id) {
        return curriculoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse gerar(@Valid @RequestBody CurriculoRequest request) {
        return curriculoService.gerar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse atualizar(@PathVariable String id, @Valid @RequestBody CurriculoRequest request) {
        return curriculoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void excluir(@PathVariable String id) {
        curriculoService.excluir(id);
    }

    @PostMapping("/{id}/abrir-periodo")
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse abrirPeriodo(@PathVariable String id) {
        return curriculoService.abrirPeriodo(id);
    }

    @PostMapping("/{id}/encerrar-periodo")
    @PreAuthorize("hasRole('SECRETARIA')")
    public EncerramentoPeriodoResponse encerrarPeriodo(@PathVariable String id) {
        return curriculoService.encerrarPeriodo(id);
    }
}
