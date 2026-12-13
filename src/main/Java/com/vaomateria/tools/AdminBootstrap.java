package com.vaomateria.tools;

import com.vaomateria.conexao.Conexao;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

public final class AdminBootstrap {
    private AdminBootstrap() { }

    public static void main(String[] args) throws SQLException {
        String username = System.getenv("ADMIN_INITIAL_USERNAME");
        String password = System.getenv("ADMIN_INITIAL_PASSWORD");
        if (blank(username) || blank(password)) {
            System.out.println("Bootstrap ignorado: defina ADMIN_INITIAL_USERNAME e ADMIN_INITIAL_PASSWORD para criar o primeiro administrador.");
            return;
        }
        if (!username.matches("[A-Za-z0-9_.-]{3,64}") || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Nome deve ter 3–64 caracteres permitidos e senha com pelo menos 12 caracteres e no máximo 72 bytes UTF-8.");
        }

        try (Connection connection = Conexao.getConexao()) {
            try (PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM usuarios_admin");
                 ResultSet rs = count.executeQuery()) {
                if (rs.next() && rs.getLong(1) > 0) {
                    System.out.println("Bootstrap ignorado: já existe pelo menos um administrador.");
                    return;
                }
            }
            String sql = "INSERT INTO usuarios_admin (usuario, senha, tentativas_falhas) VALUES (?, ?, 0)";
            try (PreparedStatement insert = connection.prepareStatement(sql)) {
                insert.setString(1, username);
                insert.setString(2, BCrypt.hashpw(password, BCrypt.gensalt(12)));
                insert.executeUpdate();
            }
            System.out.println("Primeiro administrador criado. Remova ADMIN_INITIAL_PASSWORD do ambiente após o bootstrap.");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
