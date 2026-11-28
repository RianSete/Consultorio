package br.edu.consultorio.dao;

import br.edu.consultorio.database.ConexaoSQLite;
import br.edu.consultorio.model.Consulta;
import br.edu.consultorio.model.Medico;
import br.edu.consultorio.model.Paciente;
import br.edu.consultorio.model.Pagamento;
import br.edu.consultorio.model.enums.StatusConsulta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();

    public Consulta salvar(Consulta consulta) throws SQLException {
        String sql = """
            INSERT INTO consultas (id_paciente, id_medico, data_consulta, horario, status)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, consulta.getPaciente().getId());
            stmt.setInt(2, consulta.getMedico().getId());
            stmt.setString(3, consulta.getData().toString());
            stmt.setString(4, consulta.getHorario().toString());
            stmt.setString(5, consulta.getStatus().name());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGerado = keys.getInt(1);
                    return new Consulta(
                        idGerado,
                        consulta.getPaciente(),
                        consulta.getMedico(),
                        consulta.getData(),
                        consulta.getHorario(),
                        consulta.getStatus()
                    );
                }
            }
        }
        return consulta;
    }

    public Consulta buscarPorId(int id) throws SQLException {
        String sql = """
            SELECT id, id_paciente, id_medico, data_consulta, horario, status
            FROM consultas
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearConsulta(rs);
                }
            }
        }
        return null;
    }

    public List<Consulta> listarTodas() throws SQLException {
        String sql = """
            SELECT id, id_paciente, id_medico, data_consulta, horario, status
            FROM consultas
            ORDER BY data_consulta, horario
            """;
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                consultas.add(mapearConsulta(rs));
            }
        }
        return consultas;
    }

    public List<Consulta> listarPorPaciente(int idPaciente) throws SQLException {
        String sql = """
            SELECT id, id_paciente, id_medico, data_consulta, horario, status
            FROM consultas
            WHERE id_paciente = ?
            ORDER BY data_consulta, horario
            """;
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPaciente);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    consultas.add(mapearConsulta(rs));
                }
            }
        }
        return consultas;
    }

    public List<Consulta> listarPorMedico(int idMedico) throws SQLException {
        String sql = """
            SELECT id, id_paciente, id_medico, data_consulta, horario, status
            FROM consultas
            WHERE id_medico = ?
            ORDER BY data_consulta, horario
            """;
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMedico);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    consultas.add(mapearConsulta(rs));
                }
            }
        }
        return consultas;
    }

    public boolean atualizar(Consulta consulta) throws SQLException {
        String sql = """
            UPDATE consultas
            SET id_paciente = ?, id_medico = ?, data_consulta = ?, horario = ?, status = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, consulta.getPaciente().getId());
            stmt.setInt(2, consulta.getMedico().getId());
            stmt.setString(3, consulta.getData().toString());
            stmt.setString(4, consulta.getHorario().toString());
            stmt.setString(5, consulta.getStatus().name());
            stmt.setInt(6, consulta.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        PagamentoDAO pagamentoDAO = new PagamentoDAO();
        Pagamento pagamentoVinculado = pagamentoDAO.buscarPorConsultaId(id);
        if (pagamentoVinculado != null) {
            pagamentoDAO.remover(pagamentoVinculado.getId());
        }

        String sql = "DELETE FROM consultas WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public void removerPorPaciente(int idPaciente) throws SQLException {
        List<Consulta> consultas = listarPorPaciente(idPaciente);
        for (Consulta c : consultas) {
            remover(c.getId());
        }
    }

    public void removerPorMedico(int idMedico) throws SQLException {
        List<Consulta> consultas = listarPorMedico(idMedico);
        for (Consulta c : consultas) {
            remover(c.getId());
        }
    }

    private Consulta mapearConsulta(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int idPaciente = rs.getInt("id_paciente");
        int idMedico = rs.getInt("id_medico");

        Paciente paciente = pacienteDAO.buscarPorId(idPaciente);
        Medico medico = medicoDAO.buscarPorId(idMedico);

        LocalDate data = LocalDate.parse(rs.getString("data_consulta"));
        LocalTime horario = LocalTime.parse(rs.getString("horario"));
        StatusConsulta status = StatusConsulta.valueOf(rs.getString("status"));

        return new Consulta(id, paciente, medico, data, horario, status);
    }
}