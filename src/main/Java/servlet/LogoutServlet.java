package servlet;

import  javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet{
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        // Encerra a sessão atual
        HttpSession session = request.getSession(false);
        if (session != null){
            session.invalidate();
        }

        //Apaga o cookie "Lembrar de mim", se existir
        Cookie cookieLembrar = new Cookie("userToken", "");
        cookieLembrar.setMaxAge(0);
        cookieLembrar.setPath("/");
        response.addCookie(cookieLembrar);

        // Redireciona de volta para o login
        response.sendRedirect("login.html");
    }

}


