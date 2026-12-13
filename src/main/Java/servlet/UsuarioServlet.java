package servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import dao.Usuario;
import dao.UsuarioDAO;
import security.AdminSecurity;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {
    private static final int MAX_BODY_CHARS = 4096;
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.-]{3,64}");
    private final UsuarioDAO dao = new UsuarioDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!AdminSecurity.requireAdmin(req, resp)) return;
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            List<Usuario> lista = dao.listarTodos();
            resp.getWriter().write(gson.toJson(lista));
        } catch (Exception ex) {
            System.err.println("Falha ao listar administradores: " + ex.getMessage());
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível listar os usuários");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!AdminSecurity.requireAdmin(req, resp) || !AdminSecurity.requireSameOrigin(req, resp)) return;
        if (!isJson(req, resp)) return;
        try {
            JsonObject body = JsonParser.parseString(readLimited(req)).getAsJsonObject();
            String usuario = stringField(body, "usuario");
            String senha = stringField(body, "senha");
            if (usuario == null || !USERNAME.matcher(usuario).matches()
                    || senha == null || senha.length() < 12 || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Informe um usuário (3–64 caracteres: letras, números, ponto, hífen ou sublinhado) e senha (mínimo de 12 caracteres e máximo de 72 bytes UTF-8)");
                return;
            }
            if (dao.salvar(usuario, senha)) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                resp.getWriter().write("{\"message\":\"Usuário criado\"}");
            } else {
                writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível criar o usuário");
            }
        } catch (JsonParseException | IllegalStateException ex) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
        } catch (BodyTooLargeException ex) {
            writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Requisição muito grande");
        } catch (Exception ex) {
            System.err.println("Falha ao criar administrador: " + ex.getMessage());
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível criar o usuário");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!AdminSecurity.requireAdmin(req, resp) || !AdminSecurity.requireSameOrigin(req, resp)) return;
        String idText = req.getParameter("id");
        try {
            int id = Integer.parseInt(idText == null ? "" : idText);
            String usuarioAtual = (String) req.getSession(false).getAttribute("usuarioLogado");
            if (!dao.excluir(id, usuarioAtual)) {
                writeError(resp, HttpServletResponse.SC_CONFLICT,
                        "Usuário não removido: não é permitido excluir a própria conta nem o último administrador");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException ex) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "ID inválido");
        } catch (Exception ex) {
            System.err.println("Falha ao remover administrador: " + ex.getMessage());
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível remover o usuário");
        }
    }

    private boolean isJson(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String type = req.getContentType();
        if (type != null && type.toLowerCase().startsWith("application/json")) return true;
        writeError(resp, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Envie application/json");
        return false;
    }

    private String readLimited(HttpServletRequest req) throws IOException, BodyTooLargeException {
        if (req.getContentLengthLong() > MAX_BODY_CHARS) throw new BodyTooLargeException();
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            char[] buffer = new char[1024];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                body.append(buffer, 0, count);
                if (body.length() > MAX_BODY_CHARS) throw new BodyTooLargeException();
            }
        }
        return body.toString();
    }

    private String stringField(JsonObject body, String name) {
        return body.has(name) && !body.get(name).isJsonNull() && body.get(name).isJsonPrimitive()
                ? body.get(name).getAsString().trim() : null;
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(java.util.Collections.singletonMap("message", message)));
    }

    private static class BodyTooLargeException extends Exception { }
}
