package servlet;

import com.google.gson.Gson;
import dao.ProjetoDAO;
import com.vaomateria.dao.FeedbackDAO;
import security.AdminSecurity;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/dadosDashboard")
public class DashboardDataServlet extends HttpServlet {
    private final ProjetoDAO projetoDAO = new ProjetoDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!AdminSecurity.requireAdmin(request, response)) return;
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        try {
            String usuario = (String) request.getSession(false).getAttribute("usuarioLogado");
            int anoAtual = Year.now().getValue();
            Map<String, Object> dados = new LinkedHashMap<>();
            dados.put("usuario", usuario);
            dados.put("aIniciar", projetoDAO.contarPorStatus("A_INICIAR"));
            dados.put("emAndamento", projetoDAO.contarPorStatus("EM_ANDAMENTO"));
            dados.put("concluidosAno", projetoDAO.contarConcluidosPorAno(anoAtual));
            dados.put("dadosGrafico", projetoDAO.buscarEntregasMensaisPorAno(anoAtual));
            dados.put("mensagens", feedbackDAO.contarPendentes());
            response.getWriter().write(gson.toJson(dados));
        } catch (Exception ex) {
            System.err.println("Falha ao carregar dados do dashboard: " + ex.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\":\"Não foi possível carregar o painel\"}");
        }
    }
}
