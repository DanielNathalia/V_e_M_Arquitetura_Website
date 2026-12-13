package servlet;

import dao.UsuarioDAO;
import security.AdminSecurity;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!AdminSecurity.requireSameOrigin(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        String usuario = request.getParameter("usuario");
        String senha = request.getParameter("senha");
        UsuarioDAO.StatusLogin status = usuarioDAO.autenticar(usuario, senha);

        if (status == UsuarioDAO.StatusLogin.SUCESSO) {
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) oldSession.invalidate();
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(30 * 60);
            session.setAttribute("usuarioLogado", usuario.trim());
            response.setHeader("Cache-Control", "no-store");
            response.sendRedirect(request.getContextPath() + "/admin/dashboard.html");
            return;
        }

        String code = status == UsuarioDAO.StatusLogin.BLOQUEADO ? "bloqueado"
                : status == UsuarioDAO.StatusLogin.ERRO_DB ? "db" : "1";
        response.sendRedirect(request.getContextPath() + "/login.html?erro=" + code);
    }
}
