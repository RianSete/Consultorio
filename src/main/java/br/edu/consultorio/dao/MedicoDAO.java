package br.edu.consultorio.dao;

import br.edu.consultorio.database.ConexaoSQLite;
import br.edu.consultorio.model.Medico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MedicoDAO {

    public Medico salvar(Medico medico) throws SQLException {
        String sql = """
            INSERT INTO medicos (nome, cpf, telefone, senha, crm, especialidade)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCpf());
            stmt.setString(3, medico.getTelefone());
            stmt.setString(4, medico.getSenha());
            stmt.setString(5, medico.getCrm());
            stmt.setString(6, medico.getEspecialidade());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGerado = keys.getInt(1);
                    return new Medico(
                        idGerado,
                        medico.getNome(),
                        medico.getCpf(),
                        medico.getTelefone(),
                        medico.getSenha(),
                        medico.getCrm(),
                        medico.getEspecialidade()
                    );
                }
            }
        }
        return medico;
    }

    public Medico buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, crm, especialidade FROM medicos WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearMedico(rs);
                }
            }
        }
        return null;
    }

    public Medico buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, crm, especialidade FROM medicos WHERE cpf = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearMedico(rs);
                }
            }
        }
        return null;
    }

    public List<Medico> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone, senha, crm, especialidade FROM medicos ORDER BY nome";
        List<Medico> medicos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                medicos.add(mapearMedico(rs));
            }
        }
        return medicos;
    }

    public boolean atualizar(Medico medico) throws SQLException {
        String sql = """
            UPDATE medicos
            SET nome = ?, cpf = ?, telefone = ?, senha = ?, crm = ?, especialidade = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCpf());
            stmt.setString(3, medico.getTelefone());
            stmt.setString(4, medico.getSenha());
            stmt.setString(5, medico.getCrm());
            stmt.setString(6, medico.getEspecialidade());
            stmt.setInt(7, medico.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        String sql = "DELETE FROM medicos WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Medico mapearMedico(ResultSet rs) throws SQLException {
        return new Medico(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("cpf"),
            rs.getString("telefone"),
            rs.getString("senha"),
            rs.getString("crm"),
            rs.getString("especialidade")
        );
    }
}