/*!
* Capivara do Rio Doce - scripts.js
* Valida o e-mail dos formulários de lista de espera.
* (Substitui o SB Forms do template original por JavaScript simples.)
*/
window.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.form-subscribe').forEach((form) => {
        const input = form.querySelector('input[type="email"]');
        const erro = form.querySelector('.invalid-feedback');
        const sucesso = form.querySelector('.msg-sucesso-wrap');

        form.addEventListener('submit', (evento) => {
            evento.preventDefault();
            const valido = input.value.trim() !== '' && input.checkValidity();
            input.classList.toggle('is-invalid', !valido);
            erro.classList.toggle('d-block', !valido);
            if (!valido) {
                erro.textContent = input.value.trim() === ''
                    ? 'Digite seu e-mail para entrar na lista.'
                    : 'Esse e-mail não parece válido. Confira e tente de novo.';
                input.focus();
                return;
            }
            // Aqui entraria o envio real (API / back-end). Na atividade, só confirmamos na tela.
            sucesso.querySelector('.email-confirmado').textContent = input.value.trim();
            sucesso.classList.remove('d-none');
            form.querySelector('.row').classList.add('d-none');
            erro.classList.remove('d-block');
        });
    });
});
