package servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.vaomateria.dao.FeedbackDAO;
import com.vaomateria.model.Feedback;
import security.AdminSecurity;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@WebServlet("/api/feedbacks/*")
public class FeedbackServlet extends HttpServlet {
    private static final int MAX_BODY_CHARS = 8192;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private FeedbackDAO feedbackDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        feedbackDAO = new FeedbackDAO();
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setJson(response);
        String pathInfo = request.getPathInfo();
        try {
            if ("/aprovados".equals(pathInfo)) {
                List<Feedback> feedbacks = feedbackDAO.listarFeedbacksAprovados();
                response.getWriter().print(gson.toJson(feedbacks));
                return;
            }
            if (!AdminSecurity.requireAdmin(request, response)) return;
            if (pathInfo == null || "/".equals(pathInfo) || "/all".equals(pathInfo)) {
                response.getWriter().print(gson.toJson(feedbackDAO.listarTodosFeedbacks()));
                return;
            }
            int id = parseId(pathInfo);
            Feedback feedback = feedbackDAO.buscarFeedbackPorId(id);
            if (feedback == null) {
                writeError(response, HttpServletResponse.SC_NOT_FOUND, "Feedback não encontrado");
                return;
            }
            response.getWriter().print(gson.toJson(feedback));
        } catch (NumberFormatException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "ID de feedback inválido");
        } catch (Exception ex) {
            System.err.println("Falha ao consultar feedbacks: " + ex.getMessage());
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setJson(response);
        if (!AdminSecurity.requireSameOrigin(request, response)) return;
        if (!"/enviar".equals(request.getPathInfo())) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "Rota não encontrada");
            return;
        }
        if (!isJson(request, response)) return;
        try {
            Feedback feedback = gson.fromJson(readLimited(request), Feedback.class);
            if (feedback == null || !validFeedback(feedback)) {
                writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Preencha nome, e-mail e mensagem em formatos válidos");
                return;
            }
            feedback.setNome(feedback.getNome().trim());
            feedback.setEmail(feedback.getEmail().trim());
            feedback.setMensagem(feedback.getMensagem().trim());
            feedback.setStatus("pendente");
            feedback.setDataEnvio(LocalDateTime.now());
            feedbackDAO.inserirFeedback(feedback);
            new com.vaomateria.service.EmailService().sendNewFeedbackNotification(feedback);
            response.setStatus(HttpServletResponse.SC_CREATED);
            response.getWriter().print(gson.toJson(Collections.singletonMap("message", "Mensagem recebida")));
        } catch (BodyTooLargeException ex) {
            writeError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Mensagem muito grande");
        } catch (JsonParseException | IllegalStateException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
        } catch (Exception ex) {
            System.err.println("Falha ao receber feedback: " + ex.getMessage());
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível enviar a mensagem");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setJson(response);
        if (!AdminSecurity.requireAdmin(request, response) || !AdminSecurity.requireSameOrigin(request, response)) return;
        String[] parts = pathParts(request.getPathInfo());
        if (parts == null || parts.length != 2 || !"status".equals(parts[1])) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Formato de URL inválido para atualização");
            return;
        }
        if (!isJson(request, response)) return;
        try {
            int id = Integer.parseInt(parts[0]);
            Feedback payload = gson.fromJson(readLimited(request), Feedback.class);
            String status = payload == null ? null : payload.getStatus();
            if (!("aprovado".equals(status) || "rejeitado".equals(status) || "pendente".equals(status))) {
                writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Status inválido");
                return;
            }
            if (!feedbackDAO.atualizarStatusFeedback(id, status)) {
                writeError(response, HttpServletResponse.SC_NOT_FOUND, "Feedback não encontrado");
                return;
            }
            response.getWriter().print("{\"message\":\"Status atualizado\"}");
        } catch (NumberFormatException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "ID de feedback inválido");
        } catch (BodyTooLargeException ex) {
            writeError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Requisição muito grande");
        } catch (JsonParseException | IllegalStateException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
        } catch (Exception ex) {
            System.err.println("Falha ao atualizar feedback: " + ex.getMessage());
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível atualizar o feedback");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setJson(response);
        if (!AdminSecurity.requireAdmin(request, response) || !AdminSecurity.requireSameOrigin(request, response)) return;
        String[] parts = pathParts(request.getPathInfo());
        if (parts == null || parts.length != 1) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Formato de URL inválido para exclusão");
            return;
        }
        try {
            int id = Integer.parseInt(parts[0]);
            if (!feedbackDAO.deletarFeedback(id)) {
                writeError(response, HttpServletResponse.SC_NOT_FOUND, "Feedback não encontrado");
                return;
            }
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "ID de feedback inválido");
        } catch (Exception ex) {
            System.err.println("Falha ao excluir feedback: " + ex.getMessage());
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível excluir o feedback");
        }
    }

    private boolean validFeedback(Feedback feedback) {
        String nome = feedback.getNome();
        String email = feedback.getEmail();
        String mensagem = feedback.getMensagem();
        return nome != null && !nome.isBlank() && nome.trim().length() <= 100
                && email != null && email.trim().length() <= 254 && EMAIL.matcher(email.trim()).matches()
                && mensagem != null && mensagem.trim().length() >= 3 && mensagem.trim().length() <= 4000;
    }

    private boolean isJson(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("application/json")) return true;
        writeError(response, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Envie application/json");
        return false;
    }

    private String readLimited(HttpServletRequest request) throws IOException, BodyTooLargeException {
        if (request.getContentLengthLong() > MAX_BODY_CHARS) throw new BodyTooLargeException();
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            char[] buffer = new char[2048];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                body.append(buffer, 0, count);
                if (body.length() > MAX_BODY_CHARS) throw new BodyTooLargeException();
            }
        }
        return body.toString();
    }

    private int parseId(String pathInfo) {
        String[] parts = pathParts(pathInfo);
        if (parts == null || parts.length != 1) throw new NumberFormatException("Invalid path");
        return Integer.parseInt(parts[0]);
    }

    private String[] pathParts(String pathInfo) {
        if (pathInfo == null || !pathInfo.startsWith("/")) return null;
        String value = pathInfo.substring(1);
        if (value.isEmpty() || value.endsWith("/")) return null;
        return value.split("/", -1);
    }

    private void setJson(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-store");
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.getWriter().print(gson.toJson(Collections.singletonMap("message", message)));
    }

    private static class BodyTooLargeException extends Exception { }
}

class LocalDateTimeAdapter implements com.google.gson.JsonSerializer<LocalDateTime>, com.google.gson.JsonDeserializer<LocalDateTime> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public com.google.gson.JsonElement serialize(LocalDateTime value, java.lang.reflect.Type type,
                                                 com.google.gson.JsonSerializationContext context) {
        return value == null ? com.google.gson.JsonNull.INSTANCE : new com.google.gson.JsonPrimitive(FORMATTER.format(value));
    }

    @Override
    public LocalDateTime deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type type,
                                     com.google.gson.JsonDeserializationContext context) throws com.google.gson.JsonParseException {
        return json == null || json.isJsonNull() ? null : LocalDateTime.parse(json.getAsString(), FORMATTER);
    }
}
