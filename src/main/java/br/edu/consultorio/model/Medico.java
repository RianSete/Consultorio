package br.edu.consultorio.model;

public class Medico extends Pessoa {
    private String crm;
    private String especialidade;

    public Medico(int id, String nome, String cpf, String telefone, String senha, String crm, String especialidade) {
        super(id, nome, cpf, telefone, senha);
        this.crm = crm;
        this.especialidade = especialidade;
    }

    public Medico(int id, String nome, String cpf, String telefone, String crm, String especialidade) {
        this(id, nome, cpf, telefone, "", crm, especialidade);
    }

    public String getCrm() {
        return crm;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}