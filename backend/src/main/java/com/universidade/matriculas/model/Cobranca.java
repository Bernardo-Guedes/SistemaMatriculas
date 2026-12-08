package com.universidade.matriculas.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Registro recebido pelo sistema de cobranças: as disciplinas que o aluno
 * deve pagar em um semestre. É atualizado a cada notificação do sistema de matrículas.
 */
@Document(collection = "cobrancas")
public class Cobranca {

    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private List<ItemCobranca> itens = new ArrayList<>();
    private double valorTotal;
    private LocalDateTime atualizadaEm;

    public Cobranca() {
    }

    public Cobranca(String alunoId, String semestre) {
        this.alunoId = alunoId;
        this.semestre = semestre;
    }

    public void substituirItens(List<ItemCobranca> novosItens) {
        this.itens = new ArrayList<>(novosItens);
        this.valorTotal = itens.stream().mapToDouble(ItemCobranca::valor).sum();
        this.atualizadaEm = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<ItemCobranca> getItens() { return itens; }
    public void setItens(List<ItemCobranca> itens) { this.itens = itens; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
    public void setAtualizadaEm(LocalDateTime atualizadaEm) { this.atualizadaEm = atualizadaEm; }
}
