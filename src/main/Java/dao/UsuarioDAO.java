package dao;

import com.vaomateria.conexao.Conexao;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    public enum StatusLogin { SUCESSO, CREDENCIAIS_INVALIDAS, BLOQUEADO, ERRO_DB }

    public StatusLogin autenticar(String usuario, String senhaDigitada) {
        if (usuario == null || usuario.isBlank() || senhaDigitada == null || senhaDigitada.isEmpty()) {
            return StatusLogin.CREDENCIAIS_INVALIDAS;
        }
        String sql = "SELECT id, senha, tentativas_falhas, bloqueado_ate FROM usuarios_admin WHERE usuario = ?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) return StatusLogin.CREDENCIAIS_INVALIDAS;
                int id = rs.getInt("id");
                String hashBanco = rs.getString("senha");
                int tentativas = rs.getInt("tentativas_falhas");
                Timestamp bloqueadoAte = rs.getTimestamp("bloqueado_ate");
                if (bloqueadoAte != null && bloqueadoAte.after(new Timestamp(System.currentTimeMillis()))) {
                    return StatusLogin.BLOQUEADO;
                }
                boolean senhaValida;
                try {
                    senhaValida = hashBanco != null && BCrypt.checkpw(senhaDigitada, hashBanco);
                } catch (IllegalArgumentException ex) {
                    senhaValida = false;
                }
                if (senhaValida) {
                    zerarTentativas(conn, id);
                    return StatusLogin.SUCESSO;
                }
                registrarTentativaInvalida(conn, id, tentativas + 1);
                return StatusLogin.CREDENCIAIS_INVALIDAS;
            }
        } catch (SQLException ex) {
            System.err.println("Falha ao autenticar usuário: " + ex.getMessage());
            return StatusLogin.ERRO_DB;
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, usuario FROM usuarios_admin ORDER BY id ASC";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) lista.add(new Usuario(rs.getInt("id"), rs.getString("usuario")));
        }
        return lista;
    }

    public boolean salvar(String nomeUsuario, String senhaPura) throws SQLException {
        if (nomeUsuario == null || !nomeUsuario.matches("[A-Za-z0-9_.-]{3,64}") || senhaPura == null
                || senhaPura.length() < 12 || senhaPura.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Usuário ou senha fora dos limites permitidos.");
        }
        String sql = "INSERT INTO usuarios_admin (usuario, senha, tentativas_falhas) VALUES (?, ?, 0)";
        String senhaHash = BCrypt.hashpw(senhaPura, BCrypt.gensalt(12));
        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeUsuario);
            stmt.setString(2, senhaHash);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id, String usuarioAtual) throws SQLException {
        String sql = "DELETE FROM usuarios_admin WHERE id = ? AND usuario <> ? " +
                "AND (SELECT COUNT(*) FROM usuarios_admin) > 1";
        try (Connection conn = Conexao.getConexao()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (Statement lock = conn.createStatement()) {
                // Serializa mudanças administrativas para impedir exclusão concorrente do último usuário.
                lock.execute("LOCK TABLE usuarios_admin IN SHARE ROW EXCLUSIVE MODE");
                boolean deleted;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, id);
                    stmt.setString(2, usuarioAtual);
                    deleted = stmt.executeUpdate() > 0;
                }
                conn.commit();
                return deleted;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private void zerarTentativas(Connection conn, int id) throws SQLException {
        String sql = "UPDATE usuarios_admin SET tentativas_falhas = 0, bloqueado_ate = NULL WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private void registrarTentativaInvalida(Connection conn, int id, int novasTentativas) throws SQLException {
        String sql = novasTentativas >= 5
                ? "UPDATE usuarios_admin SET tentativas_falhas = ?, bloqueado_ate = CURRENT_TIMESTAMP + INTERVAL '15 minutes' WHERE id = ?"
                : "UPDATE usuarios_admin SET tentativas_falhas = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, novasTentativas);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }
}
