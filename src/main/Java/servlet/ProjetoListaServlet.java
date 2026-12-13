package servlet;

import com.google.gson.Gson;
import dao.ProjetoDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/projetos")
public class ProjetoListaServlet extends HttpServlet {
    private final ProjetoDAO projetoDAO = new ProjetoDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "public, max-age=60");
        response.setHeader("X-Content-Type-Options", "nosniff");
        try {
            response.getWriter().write(gson.toJson(projetoDAO.listarPublicados()));
        } catch (Exception ex) {
            System.err.println("Falha ao consultar projetos públicos: " + ex.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setHeader("Cache-Control", "no-store");
            response.getWriter().write("{\"message\":\"Não foi possível carregar os projetos\"}");
        }
    }
}
