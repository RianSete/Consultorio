package br.edu.consultorio.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class ConexaoSQLite {
    private static final String URL = "jdbc:sqlite:consultorio.db";
    private static boolean schemaInicializado = false;

    public static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        configurarConexao(conn);
        inicializarSchemaSeNecessario(conn);
        return conn;
    }

    private static void configurarConexao(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    private static synchronized void inicializarSchemaSeNecessario(Connection conn) {
        if (schemaInicializado) {
            return;
        }

        InputStream input = ConexaoSQLite.class.getResourceAsStream("/schema.sql");
        if (input == null) {
            throw new IllegalStateException("Arquivo /schema.sql não encontrado em src/main/resources.");
        }

        String sqlScript;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            sqlScript = reader.lines()
                    .filter(linha -> !linha.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler /schema.sql: " + e.getMessage(), e);
        }

        try (Statement stmt = conn.createStatement()) {
            for (String comando : sqlScript.split(";")) {
                String comandoLimpo = comando.trim();
                if (!comandoLimpo.isEmpty()) {
                    stmt.execute(comandoLimpo);
                }
            }
            schemaInicializado = true;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar o esquema do banco SQLite: " + e.getMessage(), e);
        }
    }
}