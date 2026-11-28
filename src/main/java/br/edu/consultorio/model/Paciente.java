package br.edu.consultorio.model;

public class Paciente extends Pessoa {
    private String historicoMedico;

    public Paciente(int id, String nome, String cpf, String telefone, String senha, String historicoMedico) {
        super(id, nome, cpf, telefone, senha);
        this.historicoMedico = historicoMedico;
    }

    public Paciente(int id, String nome, String cpf, String telefone, String historicoMedico) {
        this(id, nome, cpf, telefone, "", historicoMedico);
    }

    public String getHistoricoMedico() {
        return historicoMedico;
    }

    public void setHistoricoMedico(String historicoMedico) {
        this.historicoMedico = historicoMedico;
    }
}