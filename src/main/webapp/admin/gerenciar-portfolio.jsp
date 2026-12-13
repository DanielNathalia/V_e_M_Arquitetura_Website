<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List, dao.Projeto, dao.ProjetoDAO" %>
<%!
    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    response.setHeader("Cache-Control", "no-store");
    if (session.getAttribute("usuarioLogado") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html");
        return;
    }
%>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="robots" content="noindex,nofollow">
    <title>Gerenciar Portfólio — Nome da Empresa</title>
    <link rel="stylesheet" type="text/css" href="../assets/css/main.css">
    <style>
        .admin-content { padding: 3em 0; }
        .table-wrapper { background: #fff; padding: 1em; border-radius: 8px; overflow-x:auto; }
        table { width: 100%; border-collapse: collapse; }
        th { text-align: left; background: #f4f4f4; padding: 1em; }
        td { padding: 1em; border-bottom: 1px solid #eee; }
        .img-preview { width: 80px; height: 60px; object-fit: cover; border-radius: 4px; }
        .btn-add { background: #2ecc71 !important; color: #fff !important; margin-bottom: 2em; display: inline-block; padding: 0.8em 1.5em; border-radius: 4px; text-decoration: none; }
    </style>
</head>
<body>
    <nav style="background:#3d3d3d;padding:1em 0;color:#fff;">
        <div class="container" style="display:flex;justify-content:space-between;">
            <strong>Nome da Empresa | Administração</strong>
            <a href="dashboard.html" style="color:#fff;text-decoration:none;">← Voltar ao Painel</a>
        </div>
    </nav>
    <main class="container admin-content">
        <h1>Gerenciar Portfólio</h1>
        <a href="cadastrar-projeto.jsp" class="btn-add">Adicionar Novo Projeto</a>
        <div class="table-wrapper">
            <table>
                <thead><tr><th>Foto</th><th>Título</th><th>Categoria</th><th>Visibilidade</th></tr></thead>
                <tbody>
                <% try {
                    List<Projeto> projetos = new ProjetoDAO().listarTodos();
                    if (projetos.isEmpty()) { %>
                    <tr><td colspan="4" style="text-align:center;color:#888;">Nenhum projeto cadastrado.</td></tr>
                <% } else { for (Projeto projeto : projetos) { %>
                    <tr>
                        <td>
                        <% if (projeto.getImagemUrl() != null && projeto.getImagemUrl().matches("uploads/[A-Za-z0-9-]+\\.(png|jpe?g|gif)")) { %>
                            <img class="img-preview" src="../<%= escapeHtml(projeto.getImagemUrl()) %>" alt="Imagem do projeto">
                        <% } else { %>—<% } %>
                        </td>
                        <td><%= escapeHtml(projeto.getTitulo()) %></td>
                        <td><%= escapeHtml(projeto.getCategoria()) %></td>
                        <td>
                            <form method="post" action="../salvarProjeto">
                                <input type="hidden" name="acao" value="publicacao">
                                <input type="hidden" name="id" value="<%= projeto.getId() %>">
                                <input type="hidden" name="publicado" value="<%= !projeto.isPublicado() %>">
                                <button type="submit"><%= projeto.isPublicado() ? "Tornar privado" : "Publicar" %></button>
                            </form>
                            <span><%= projeto.isPublicado() ? "Público" : "Privado" %></span>
                        </td>
                    </tr>
                <% } } } catch (Exception ex) { application.log("Falha ao listar projetos", ex); %>
                    <tr><td colspan="4" style="text-align:center;color:#b91c1c;">Não foi possível carregar os projetos.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</body>
</html>
