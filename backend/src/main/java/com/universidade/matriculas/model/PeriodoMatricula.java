package com.universidade.matriculas.model;

import java.time.LocalDate;

/** Período em que os alunos podem se matricular e cancelar matrículas (embutido no Currículo). */
public class PeriodoMatricula {

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private StatusPeriodo status = StatusPeriodo.PLANEJADO;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(LocalDate dataInicio, LocalDate dataFim) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    /** O período só aceita operações se foi aberto pela secretaria e a data atual está dentro do intervalo. */
    public boolean estaAberto(LocalDate hoje) {
        return status == StatusPeriodo.ABERTO
                && !hoje.isBefore(dataInicio)
                && !hoje.isAfter(dataFim);
    }

    public void abrir() {
        status = StatusPeriodo.ABERTO;
    }

    public void encerrar() {
        status = StatusPeriodo.ENCERRADO;
    }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public StatusPeriodo getStatus() { return status; }
    public void setStatus(StatusPeriodo status) { this.status = status; }
}
