document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('form-feedback');
    if (!form) return;

    const basePath = window.location.pathname.replace(/\/[^/]*$/, '');
    const endpoint = `${basePath}/api/feedbacks/enviar`;
    const feedback = (message, kind) => {
        let box = document.getElementById(`feedback-${kind}`);
        if (!box) {
            box = document.createElement('p');
            box.id = `feedback-${kind}`;
            box.setAttribute('role', kind === 'erro' ? 'alert' : 'status');
            form.prepend(box);
        }
        box.textContent = message;
        box.hidden = false;
    };

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const nome = form.querySelector('[name="nome"]')?.value.trim() || '';
        const email = form.querySelector('[name="_replyto"]')?.value.trim() || '';
        const mensagem = form.querySelector('[name="mensagem"]')?.value.trim() || '';
        if (!nome || !email || !mensagem) {
            feedback('Preencha nome, e-mail e mensagem.', 'erro');
            return;
        }

        const submit = form.querySelector('[type="submit"]');
        if (submit) {
            submit.disabled = true;
            submit.value = 'Enviando…';
        }
        document.getElementById('feedback-erro')?.setAttribute('hidden', '');
        document.getElementById('feedback-sucesso')?.setAttribute('hidden', '');

        try {
            const response = await fetch(endpoint, {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nome, email, mensagem })
            });
            if (!response.ok) throw new Error(`Falha ao enviar (${response.status})`);
            form.reset();
            feedback('Mensagem enviada. Obrigado pelo contato.', 'sucesso');
        } catch (error) {
            console.error('Erro ao enviar mensagem:', error);
            feedback('Não foi possível enviar agora. Tente novamente mais tarde.', 'erro');
        } finally {
            if (submit) {
                submit.disabled = false;
                submit.value = 'Enviar Mensagem';
            }
        }
    });
});
