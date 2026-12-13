document.getElementById('formLogin').addEventListener('submit', function(e) {
    e.preventDefault();

    const usuario = document.getElementById('usuario').value;
    const senha = document.getElementById('senha').value;


    const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/traco_dois/usuarios.html';

    const ENDPOINT_USUARIOS = API_BASE_URL + '/usuarios';
    const ENDPOINT_LOGIN = API_BASE_URL + '/login';
    const ENDPOINT_FEEDBACKS = API_BASE_URL + '/feedbacks/aprovados';


    fetch(ENDPOINT_USUARIOS, { /* ... */ } );
    fetch(ENDPOINT_LOGIN, { /* ... */ });
    fetch(ENDPOINT_FEEDBACKS, { /* ... */ });

    const LOGIN_API_URL = API_BASE_URL + '/login.html';
    fetch(LOGIN_API_URL, {
        // ...
    } );

    const btn = this.querySelector('button');
    btn.disabled = true;
    btn.innerText = 'Verificando...';

    fetch(API_URL, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ usuario, senha })
    })
    .then(response => {
        if (response.ok) {
            // Se o login for bem sucedido, salva um token ou flag e vai para o admin
            localStorage.setItem('admin_logado', 'true');
            window.location.href = 'admin/dashboard.html';
        } else {
            document.getElementById('msg-error').style.display = 'block';
        }
    })
    .catch(error => {
        console.error('Erro:', error);
        alert('Erro ao conectar com o servidor.');
    })
    .finally(() => {
        btn.disabled = false;
        btn.innerText = 'Entrar';
    });
    
});
