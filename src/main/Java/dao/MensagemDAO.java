package dao;

import com.vaomateria.conexao.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MensagemDAO {

    public boolean salvarMensagem(String nome, String email, String telefone, String mensagem) {
        String sql = "INSERT INTO mensagens_contato (nome, email, telefone, mensagem) VALUES (?, ?, ?, ?)";
        
        // Assumindo que você já tem uma classe Conexao que retorna a conexão com o PostgreSQL
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nome);
            stmt.setString(2, email);
            stmt.setString(3, telefone);
            stmt.setString(4, mensagem);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao salvar mensagem: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
