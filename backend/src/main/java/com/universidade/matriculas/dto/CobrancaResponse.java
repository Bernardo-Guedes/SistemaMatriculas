package com.universidade.matriculas.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.universidade.matriculas.model.Cobranca;
import com.universidade.matriculas.model.ItemCobranca;

public record CobrancaResponse(String id, String semestre, List<ItemCobranca> itens, double valorTotal,
        LocalDateTime atualizadaEm) {

    public static CobrancaResponse de(Cobranca c) {
        return new CobrancaResponse(c.getId(), c.getSemestre(), c.getItens(), c.getValorTotal(), c.getAtualizadaEm());
    }
}
