package com.vaomateria.dao;

import com.vaomateria.conexao.Conexao;
import com.vaomateria.model.Feedback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {
    public void inserirFeedback(Feedback feedback) throws SQLException {
        String sql = "INSERT INTO feedbacks (nome, email, mensagem, status, data_envio) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, feedback.getNome());
            stmt.setString(2, feedback.getEmail());
            stmt.setString(3, feedback.getMensagem());
            stmt.setString(4, feedback.getStatus());
            stmt.setTimestamp(5, Timestamp.valueOf(feedback.getDataEnvio()));
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) feedback.setId(rs.getInt(1));
            }
        }
    }

    public List<Feedback> listarTodosFeedbacks() throws SQLException {
        String sql = "SELECT id, nome, email, mensagem, status, data_envio FROM feedbacks ORDER BY data_envio DESC";
        List<Feedback> feedbacks = new ArrayList<>();
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) feedbacks.add(mapFeedback(rs, true));
        }
        return feedbacks;
    }

    /** Consulta pública sem dados de contato. */
    public List<Feedback> listarFeedbacksAprovados() throws SQLException {
        String sql = "SELECT id, nome, mensagem, status, data_envio FROM feedbacks WHERE status = ? ORDER BY data_envio DESC";
        List<Feedback> feedbacks = new ArrayList<>();
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "aprovado");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) feedbacks.add(mapFeedback(rs, false));
            }
        }
        return feedbacks;
    }

    public int contarPendentes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM feedbacks WHERE status = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "pendente");
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Feedback buscarFeedbackPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, email, mensagem, status, data_envio FROM feedbacks WHERE id = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapFeedback(rs, true) : null;
            }
        }
    }

    public boolean atualizarStatusFeedback(int id, String status) throws SQLException {
        String sql = "UPDATE feedbacks SET status = ? WHERE id = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deletarFeedback(int id) throws SQLException {
        String sql = "DELETE FROM feedbacks WHERE id = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Feedback mapFeedback(ResultSet rs, boolean includeEmail) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("data_envio");
        return new Feedback(rs.getInt("id"), rs.getString("nome"),
                includeEmail ? rs.getString("email") : null, rs.getString("mensagem"),
                rs.getString("status"), timestamp == null ? null : timestamp.toLocalDateTime());
    }
}
