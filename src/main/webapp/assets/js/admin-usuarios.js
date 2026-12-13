(() => {
    const appPath = window.location.pathname.replace(/\/[^/]*$/, '');
    const apiUrl = `${appPath}/usuarios`;
    const tableBody = document.getElementById('tabelaUsuarios');

    async function apiFetch(url, options = {}) {
        const response = await fetch(url, { credentials: 'same-origin', ...options });
        if (response.status === 401) {
            window.location.assign(`${appPath}/login.html`);
            throw new Error('Sessão expirada. Entre novamente.');
        }
        return response;
    }

    function showMessage(message, isError = false) {
        let box = document.getElementById('user-message');
        if (!box) {
            box = document.createElement('p');
            box.id = 'user-message';
            box.setAttribute('role', 'status');
            document.querySelector('.add-user-form')?.after(box);
        }
        box.textContent = message;
        box.style.color = isError ? '#b91c1c' : '#15803d';
    }

    async function carregarUsuarios() {
        if (!tableBody) return;
        tableBody.replaceChildren();
        const loading = document.createElement('tr');
        const loadingCell = document.createElement('td');
        loadingCell.colSpan = 3;
        loadingCell.textContent = 'Carregando usuários…';
        loading.appendChild(loadingCell);
        tableBody.appendChild(loading);

        try {
            const response = await apiFetch(apiUrl);
            if (!response.ok) throw new Error(`Falha ao carregar (${response.status})`);
            const users = await response.json();
            tableBody.replaceChildren();
            if (!Array.isArray(users) || users.length === 0) {
                const row = document.createElement('tr');
                const cell = document.createElement('td');
                cell.colSpan = 3;
                cell.textContent = 'Nenhum administrador cadastrado.';
                row.appendChild(cell);
                tableBody.appendChild(row);
                return;
            }

            users.forEach((user) => {
                const row = document.createElement('tr');
                const idCell = document.createElement('td');
                const userCell = document.createElement('td');
                const actionCell = document.createElement('td');
                idCell.textContent = String(user.id ?? '');
                userCell.textContent = String(user.usuario ?? '');
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'btn-three-admin btn-delete-admin';
                button.textContent = 'Excluir';
                button.addEventListener('click', () => excluirUsuario(user.id));
                actionCell.appendChild(button);
                row.append(idCell, userCell, actionCell);
                tableBody.appendChild(row);
            });
        } catch (error) {
            tableBody.replaceChildren();
            const row = document.createElement('tr');
            const cell = document.createElement('td');
            cell.colSpan = 3;
            cell.textContent = 'Não foi possível carregar a lista. Verifique a sessão e tente novamente.';
            row.appendChild(cell);
            tableBody.appendChild(row);
            console.error(error);
        }
    }

    async function adicionarUsuario() {
        const usernameInput = document.getElementById('novoUsuario');
        const passwordInput = document.getElementById('novaSenha');
        const usuario = usernameInput?.value.trim() || '';
        const senha = passwordInput?.value || '';
        if (!usuario || senha.length < 12 || new TextEncoder().encode(senha).length > 72) {
            showMessage('Informe um usuário e uma senha com pelo menos 12 caracteres e até 72 bytes UTF-8.', true);
            return;
        }

        try {
            const response = await apiFetch(apiUrl, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ usuario, senha })
            });
            if (!response.ok) {
                const payload = await response.json().catch(() => ({}));
                throw new Error(payload.message || `Falha ao criar usuário (${response.status})`);
            }
            usernameInput.value = '';
            passwordInput.value = '';
            showMessage('Administrador criado com sucesso.');
            await carregarUsuarios();
        } catch (error) {
            showMessage(error.message || 'Não foi possível criar o usuário.', true);
        }
    }

    async function excluirUsuario(id) {
        if (!window.confirm('Tem certeza de que deseja excluir este administrador?')) return;
        try {
            const response = await apiFetch(`${apiUrl}?id=${encodeURIComponent(id)}`, { method: 'DELETE' });
            if (!response.ok) {
                const payload = await response.json().catch(() => ({}));
                throw new Error(payload.message || `Falha ao excluir (${response.status})`);
            }
            showMessage('Administrador removido.');
            await carregarUsuarios();
        } catch (error) {
            showMessage(error.message || 'Não foi possível remover o usuário.', true);
        }
    }

    window.adicionarUsuario = adicionarUsuario;
    window.excluirUsuario = excluirUsuario;
    window.addEventListener('DOMContentLoaded', carregarUsuarios);
})();
