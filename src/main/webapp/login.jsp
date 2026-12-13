<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" %>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login Administrativo - Traço Dois</title>
    <link rel="stylesheet" type="text/css" href="assets/css/main.css">
    <style>
        body {
            background: #3d3d3d !important;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            margin: 0;
        }
        .login-container {
            background: #fff;
            padding: 3em;
            border-radius: 8px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.3);
            width: 100%;
            max-width: 400px;
            text-align: center;
        }
        .login-container h1 {
            color: #3d3d3d;
            font-weight: 100;
            margin-bottom: 1.5em;
            font-size: 2em;
        }
        .login-container .field {
            margin-bottom: 1.5em;
            text-align: left;
        }
        .login-container label {
            color: #666;
            font-size: 0.9em;
            margin-bottom: 0.5em;
            display: block;
        }
        .login-container input {
            background: #f4f4f4 !important;
            border: 1px solid #ddd !important;
            color: #333 !important;
        }
        .login-container .button {
            width: 100%;
            margin-top: 1em;
        }
        .error-msg {
            color: #e74c3c;
            margin-bottom: 1em;
            font-size: 0.9em;
        }
    </style>
</head>
<body>

    <div class="login-container">
        <h1>Traço Dois</h1>
        <p style="margin-bottom: 2em; color: #888;">Painel Administrativo</p>

        <% if(request.getParameter("erro") != null) { %>
            <div class="error-msg">Usuário ou senha incorretos.</div>
        <% } %>

        <form action="efetuarLogin" method="post">
            <div class="field">
                <label for="usuario">Usuário</label>
                <input type="text" name="usuario" id="usuario" required />
            </div>
            <div class="field">
                <label for="senha">Senha</label>
                <input type="password" name="senha" id="senha" required />
            </div>
            <ul class="actions">
                <li><input type="submit" value="Entrar" class="primary" /></li>
            </ul>
        </form>
        
        <p style="margin-top: 2em; font-size: 0.8em; color: #aaa;">
            <a href="index_old.jsp" style="border: none;">&larr; Voltar para o site</a>
        </p>
    </div>

</body>
</html>
