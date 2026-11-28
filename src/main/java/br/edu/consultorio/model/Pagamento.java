package br.edu.consultorio.model;

import br.edu.consultorio.model.enums.StatusPagamento;
import java.time.LocalDate;

public class Pagamento {
    private int id;
    private double valor;
    private LocalDate dataPagamento;
    private StatusPagamento status;

    public Pagamento(int id, double valor) {
        this.id = id;
        this.valor = valor;
        this.status = StatusPagamento.PENDENTE;
    }

    public Pagamento(int id, double valor, LocalDate dataPagamento, StatusPagamento status) {
        this.id = id;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
        this.status = status;
    }

    public void processarPagamento() {
        this.status = StatusPagamento.PAGO;
        this.dataPagamento = LocalDate.now();
    }

    public void cancelarPagamento() {
        this.status = StatusPagamento.CANCELADO;
    }

    public int getId() {
        return id;
    }

    public double getValor() {
        return valor;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public StatusPagamento getStatus() {
        return status;
    }
}