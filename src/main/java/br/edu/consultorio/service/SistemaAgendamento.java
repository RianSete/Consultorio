package br.edu.consultorio.service;

import br.edu.consultorio.dao.ConsultaDAO;
import br.edu.consultorio.dao.MedicoDAO;
import br.edu.consultorio.dao.PacienteDAO;
import br.edu.consultorio.model.Admin;
import br.edu.consultorio.model.Consulta;
import br.edu.consultorio.model.Medico;
import br.edu.consultorio.model.Paciente;
import br.edu.consultorio.model.Pessoa;
import br.edu.consultorio.model.enums.StatusConsulta;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

public class SistemaAgendamento {

    private final PacienteDAO pacienteDAO;
    private final MedicoDAO medicoDAO;
    private final ConsultaDAO consultaDAO;

    public SistemaAgendamento() {
        this.pacienteDAO = new PacienteDAO();
        this.medicoDAO = new MedicoDAO();
        this.consultaDAO = new ConsultaDAO();
    }

    public SistemaAgendamento(PacienteDAO pacienteDAO, MedicoDAO medicoDAO, ConsultaDAO consultaDAO) {
        this.pacienteDAO = pacienteDAO;
        this.medicoDAO = medicoDAO;
        this.consultaDAO = consultaDAO;
    }

    public Pessoa autenticar(String cpf, String senha) throws SQLException {
        if (cpf == null || cpf.isBlank() || senha == null || senha.isEmpty()) {
            return null;
        }

        String cpfNormalizado = cpf.trim();
        if ("admin".equalsIgnoreCase(cpfNormalizado) && "admin".equals(senha)) {
            return new Admin(0, "Administrador", "admin", "", "admin");
        }

        Paciente paciente = pacienteDAO.buscarPorCpf(cpfNormalizado);
        if (paciente != null && senha.equals(paciente.getSenha())) {
            return paciente;
        }

        Medico medico = medicoDAO.buscarPorCpf(cpfNormalizado);
        if (medico != null && senha.equals(medico.getSenha())) {
            return medico;
        }

        return null;
    }

    public Paciente cadastrarPaciente(Paciente paciente) throws SQLException {
        return pacienteDAO.salvar(paciente);
    }

    public Medico cadastrarMedico(Medico medico) throws SQLException {
        return medicoDAO.salvar(medico);
    }

    public Consulta agendarConsulta(Paciente paciente, Medico medico, LocalDate data, LocalTime horario) throws SQLException {
        if (paciente == null || medico == null || data == null || horario == null) {
            throw new IllegalArgumentException("Paciente, médico, data e horário são obrigatórios.");
        }

        List<Consulta> existentes = consultaDAO.listarTodas();

        boolean conflitoMedico = existentes.stream().anyMatch(c ->
            c.getMedico() != null
            && c.getMedico().getId() == medico.getId()
            && data.equals(c.getData())
            && horario.equals(c.getHorario())
            && c.getStatus() == StatusConsulta.AGENDADA
        );

        if (conflitoMedico) {
            throw new IllegalStateException("Médico já possui consulta agendada nesse dia e horário.");
        }

        Consulta novaConsulta = new Consulta(0, paciente, medico, data, horario);
        return consultaDAO.salvar(novaConsulta);
    }

    public List<Consulta> listarConsultas() throws SQLException {
        return Collections.unmodifiableList(consultaDAO.listarTodas());
    }

    public List<Medico> getMedicosCadastrados() throws SQLException {
        return Collections.unmodifiableList(medicoDAO.listarTodos());
    }

    public List<Paciente> getPacientesCadastrados() throws SQLException {
        return Collections.unmodifiableList(pacienteDAO.listarTodos());
    }
}