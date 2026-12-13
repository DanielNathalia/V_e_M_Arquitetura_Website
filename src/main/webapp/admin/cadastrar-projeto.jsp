<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" %>
<%
    if (session.getAttribute("usuarioLogado") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html");
        return;
    }
%>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Novo Projeto - Nome da Empresa</title>
    <link rel="stylesheet" type="text/css" href="../assets/css/main.css">
    <style>
        .form-container { max-width: 800px; margin: 4em auto; background: #fff; padding: 3em; border-radius: 8px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }
        .field { margin-bottom: 1.5em; }
        label { display: block; margin-bottom: 0.5em; font-weight: bold; }
        input[type="text"], textarea, select { width: 100%; padding: 0.8em; border: 1px solid #ddd; border-radius: 4px; }
    </style>
</head>
<body>
    <div class="container">
        <div class="form-container">
            <p><a href="dashboard.html">← Voltar ao painel</a></p>
            <h1>Cadastrar Novo Projeto</h1>
            <p>Preencha os dados. O projeto ficará oculto até que seja publicado.</p>
            <hr>
            
            <form action="../salvarProjeto" method="post" enctype="multipart/form-data">
                <div class="field">
                    <label for="titulo">Título do Projeto</label>
                    <input type="text" name="titulo" id="titulo" placeholder="Título do projeto" maxlength="150" required />
                </div>

                <div class="field">
                    <label for="categoria">Categoria</label>
                    <select name="categoria" id="categoria" required>
                        <option value="Marcenaria">Marcenaria</option>
                        <option value="Interiores">Interiores</option>
                        <option value="Comercial">Comercial</option>
                        <option value="Consultoria">Consultoria</option>
                    </select>
                </div>

                <div class="field">
                    <label for="descricao">Descrição / Detalhes Técnicos</label>
                    <textarea name="descricao" id="descricao" maxlength="2000" rows="4" placeholder="Conte um pouco sobre os desafios técnicos deste projeto..."></textarea>
                </div>

                <div class="field">
                    <label><input type="checkbox" name="publicado"> Publicar no portfólio público (opcional)</label>
                </div>
                <div class="field">
                    <label for="foto">Foto do Projeto</label>
                    <input type="file" name="foto" id="foto" accept=".jpg,.jpeg,.png,.gif" required />
                    <p style="font-size: 0.8em; color: #888; margin-top: 0.5em;">Formatos aceitos: JPG, PNG ou GIF. Tamanho máximo: 10 MB.</p>
                </div>

                <ul class="actions" style="margin-top: 2em;">
                    <li><input type="submit" value="Salvar Projeto" class="primary" /></li>
                    <li><a href="gerenciar-portfolio.jsp" class="button alt">Cancelar</a></li>
                </ul>
            </form>
        </div>
    </div>
</body>
</html>
