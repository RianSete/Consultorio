package br.edu.consultorio.dao;

import br.edu.consultorio.database.ConexaoSQLite;
import br.edu.consultorio.model.Pagamento;
import br.edu.consultorio.model.enums.StatusPagamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDAO {

    public Pagamento salvar(Pagamento pagamento, int idConsulta) throws SQLException {
        String sql = """
            INSERT INTO pagamentos (id_consulta, valor, data_pagamento, status)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, idConsulta);
            stmt.setDouble(2, pagamento.getValor());
            stmt.setString(3, pagamento.getDataPagamento() != null ? pagamento.getDataPagamento().toString() : null);
            stmt.setString(4, pagamento.getStatus().name());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGerado = keys.getInt(1);
                    return new Pagamento(
                        idGerado,
                        pagamento.getValor(),
                        pagamento.getDataPagamento(),
                        pagamento.getStatus()
                    );
                }
            }
        }
        return pagamento;
    }

    public Pagamento buscarPorId(int id) throws SQLException {
        String sql = """
            SELECT id, id_consulta, valor, data_pagamento, status
            FROM pagamentos
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPagamento(rs);
                }
            }
        }
        return null;
    }

    public Pagamento buscarPorConsultaId(int idConsulta) throws SQLException {
        String sql = """
            SELECT id, id_consulta, valor, data_pagamento, status
            FROM pagamentos
            WHERE id_consulta = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPagamento(rs);
                }
            }
        }
        return null;
    }

    public List<Pagamento> listarTodos() throws SQLException {
        String sql = """
            SELECT id, id_consulta, valor, data_pagamento, status
            FROM pagamentos
            ORDER BY id
            """;
        List<Pagamento> pagamentos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pagamentos.add(mapearPagamento(rs));
            }
        }
        return pagamentos;
    }

    public boolean atualizar(Pagamento pagamento, int idConsulta) throws SQLException {
        String sql = """
            UPDATE pagamentos
            SET id_consulta = ?, valor = ?, data_pagamento = ?, status = ?
            WHERE id = ?
            """;

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);
            stmt.setDouble(2, pagamento.getValor());
            stmt.setString(3, pagamento.getDataPagamento() != null ? pagamento.getDataPagamento().toString() : null);
            stmt.setString(4, pagamento.getStatus().name());
            stmt.setInt(5, pagamento.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        String sql = "DELETE FROM pagamentos WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Pagamento mapearPagamento(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        double valor = rs.getDouble("valor");
        String dataStr = rs.getString("data_pagamento");
        LocalDate dataPagamento = (dataStr != null && !dataStr.isBlank()) ? LocalDate.parse(dataStr) : null;
        StatusPagamento status = StatusPagamento.valueOf(rs.getString("status"));

        return new Pagamento(id, valor, dataPagamento, status);
    }
}