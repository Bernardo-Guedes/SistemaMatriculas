package com.universidade.matriculas.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.universidade.matriculas.dto.CobrancaResponse;
import com.universidade.matriculas.security.UsuarioAutenticado;
import com.universidade.matriculas.service.SistemaCobrancaService;

@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

    private final SistemaCobrancaService sistemaCobrancaService;

    public CobrancaController(SistemaCobrancaService sistemaCobrancaService) {
        this.sistemaCobrancaService = sistemaCobrancaService;
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<CobrancaResponse> minhas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return sistemaCobrancaService.listarDoAluno(usuario.id());
    }
}
