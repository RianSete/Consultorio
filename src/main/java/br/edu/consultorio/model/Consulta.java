package br.edu.consultorio.model;

import br.edu.consultorio.model.enums.StatusConsulta;
import java.time.LocalDate;
import java.time.LocalTime;

public class Consulta {
    private int id;
    private Paciente paciente;
    private Medico medico;
    private LocalDate data;
    private LocalTime horario;
    private StatusConsulta status;
    private Pagamento pagamento;

    public Consulta(int id, Paciente paciente, Medico medico, LocalDate data, LocalTime horario) {
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
        this.horario = horario;
        this.status = StatusConsulta.AGENDADA;
    }

    public Consulta(int id, Paciente paciente, Medico medico, LocalDate data, LocalTime horario, StatusConsulta status) {
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
        this.horario = horario;
        this.status = status;
    }
    public void cancelar() {
        this.status = StatusConsulta.CANCELADA;
        if (this.pagamento != null) {
            this.pagamento.cancelarPagamento();
        }
    }

    public void remarcar(LocalDate novaData, LocalTime novoHorario) {
        this.data = novaData;
        this.horario = novoHorario;
        this.status = StatusConsulta.AGENDADA;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public int getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public StatusConsulta getStatus() {
        return status;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }
}