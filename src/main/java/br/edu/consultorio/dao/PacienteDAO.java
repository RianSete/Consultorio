package br.edu.consultorio.dao;

import br.edu.consultorio.database.ConexaoSQLite;
import br.edu.consultorio.model.Paciente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    public Paciente salvar(Paciente paciente) throws SQLException {
        String sql = """
            INSERT INTO pacientes (nome, cpf, telefone, senha, historico_medico)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setString(3, paciente.getTelefone());
            stmt.setString(4, paciente.getSenha());
            stmt.setString(5, paciente.getHistoricoMedico());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGerado = keys.getInt(1);
                    return new Paciente(
                        idGerado,
                        paciente.getNome(),
                        paciente.getCpf(),
                        paciente.getTelefone(),
                        paciente.getSenha(),
                        paciente.getHistoricoMedico()
                    );
                }
            }
        }
        return paciente;
    }

    public Paciente buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, historico_medico FROM pacientes WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }
        }
        return null;
    }

    public Paciente buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, historico_medico FROM pacientes WHERE cpf = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }
        }
        return null;
    }

    public List<Paciente> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, historico_medico FROM pacientes ORDER BY nome";
        List<Paciente> pacientes = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pacientes.add(mapearPaciente(rs));
            }
        }
        return pacientes;
    }

    public boolean atualizar(Paciente paciente) throws SQLException {
        String sql = """
            UPDATE pacientes
            SET nome = ?, cpf = ?, telefone = ?, senha = ?, historico_medico = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setString(3, paciente.getTelefone());
            stmt.setString(4, paciente.getSenha());
            stmt.setString(5, paciente.getHistoricoMedico());
            stmt.setInt(6, paciente.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        String sql = "DELETE FROM pacientes WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Paciente mapearPaciente(ResultSet rs) throws SQLException {
        return new Paciente(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("cpf"),
            rs.getString("telefone"),
            rs.getString("senha"),
            rs.getString("historico_medico")
        );
    }
}