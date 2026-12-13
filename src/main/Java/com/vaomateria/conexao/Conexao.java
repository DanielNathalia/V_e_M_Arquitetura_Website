package com.vaomateria.conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexões PostgreSQL usando exclusivamente a configuração do ambiente. */
public final class Conexao {
    private Conexao() { }

    public static Connection conectar() throws SQLException {
        String dbUrl = requiredEnvironment("DB_URL");
        String dbUser = requiredEnvironment("DB_USER");
        String dbPassword = requiredEnvironment("DB_PASSWORD");
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver JDBC do PostgreSQL não está disponível.", ex);
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    public static Connection getConexao() throws SQLException {
        return conectar();
    }

    private static String requiredEnvironment(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Variável de ambiente obrigatória não configurada: " + name);
        }
        return value;
    }
}
