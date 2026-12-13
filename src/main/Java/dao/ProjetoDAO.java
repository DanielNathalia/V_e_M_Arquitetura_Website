package dao;

import com.vaomateria.conexao.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProjetoDAO {
    public int contarPorStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM projetos WHERE status = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contarConcluidosPorAno(int ano) throws SQLException {
        String sql = "SELECT COUNT(*) FROM projetos WHERE status = 'CONCLUIDO' " +
                "AND (ano_conclusao = ? OR EXTRACT(YEAR FROM data_conclusao) = ?)";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ano);
            stmt.setInt(2, ano);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int[] buscarEntregasMensaisPorAno(int ano) throws SQLException {
        int[] entregasPorMes = new int[12];
        String sql = "SELECT EXTRACT(MONTH FROM data_conclusao)::INTEGER AS mes, COUNT(*) AS total " +
                "FROM projetos WHERE status = 'CONCLUIDO' " +
                "AND (ano_conclusao = ? OR EXTRACT(YEAR FROM data_conclusao) = ?) " +
                "GROUP BY EXTRACT(MONTH FROM data_conclusao) ORDER BY mes";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ano);
            stmt.setInt(2, ano);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    if (mes >= 1 && mes <= 12) entregasPorMes[mes - 1] = rs.getInt("total");
                }
            }
        }
        return entregasPorMes;
    }

    public List<Projeto> listarPublicados() throws SQLException {
        String sql = "SELECT id, titulo, categoria, descricao, imagem_url, publicado FROM projetos WHERE publicado = TRUE ORDER BY id DESC";
        List<Projeto> projetos = new ArrayList<>();
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                projetos.add(new Projeto(rs.getInt("id"), rs.getString("titulo"),
                        rs.getString("categoria"), rs.getString("descricao"), rs.getString("imagem_url"), true));
            }
        }
        return projetos;
    }

    public boolean atualizarPublicado(int id, boolean publicado) throws SQLException {
        String sql = "UPDATE projetos SET publicado = ? WHERE id = ?";
        try (Connection conn = Conexao.getConexao(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, publicado);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Projeto> listarTodos() throws SQLException {
        String sql = "SELECT id, titulo, categoria, descricao, imagem_url, publicado FROM projetos ORDER BY id DESC";
        List<Projeto> projetos = new ArrayList<>();
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                projetos.add(new Projeto(rs.getInt("id"), rs.getString("titulo"),
                        rs.getString("categoria"), rs.getString("descricao"), rs.getString("imagem_url"), rs.getBoolean("publicado")));
            }
        }
        return projetos;
    }
}
