package com.universidade.matriculas.dto;

import java.util.List;

/** Resultado do fechamento do período: quais disciplinas vão ocorrer e quais foram canceladas. */
public record EncerramentoPeriodoResponse(String semestre, List<String> disciplinasAtivas,
        List<String> disciplinasCanceladas) {
}
