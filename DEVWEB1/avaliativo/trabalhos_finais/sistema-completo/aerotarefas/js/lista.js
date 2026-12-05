const corpo = document.getElementById('corpo');
const modal = new bootstrap.Modal(document.getElementById('modalExcluir'));
let idExcluir = null;

const MENSAGENS = {
  criada: 'Tarefa criada com sucesso.',
  editada: 'Tarefa atualizada com sucesso.',
  excluida: 'Tarefa excluída.'
};

function mostrarAviso(chave) {
  if (!MENSAGENS[chave]) return;

  document.getElementById('aviso').innerHTML = `
    <div class="alert alert-dismissible fade show" role="alert">
      <i class="bi bi-check-circle"></i> ${MENSAGENS[chave]}
      <button class="btn-close" data-bs-dismiss="alert" aria-label="Fechar"></button>
    </div>`;
}

function renderizar() {
  const lista = Tarefas.todas()
    .sort((a, b) => (a.entrega || '').localeCompare(b.entrega || ''));

  if (!lista.length) {
    corpo.innerHTML = `
      <tr>
        <td colspan="4" class="text-center py-5">
          Nenhuma tarefa por aqui. <a href="form.html">Crie a primeira tarefa</a>.
        </td>
      </tr>`;
    return;
  }

  corpo.innerHTML = lista.map(t => `
    <tr>
      <td>
        <strong>${esc(t.nome)}</strong>
        <div class="small text-muted text-truncate" style="max-width: 340px;">${esc(t.descricao)}</div>
      </td>
      <td class="text-nowrap">${formatarData(t.entrega)}</td>
      <td><span class="prio ${t.prioridade}">${PRIORIDADES[t.prioridade]}</span></td>
      <td class="text-end text-nowrap">
        <a class="btn btn-aero sm" href="form.html?id=${t.id}" aria-label="Editar ${esc(t.nome)}">
          <i class="bi bi-pencil-square"></i> Editar
        </a>
        <button class="btn btn-aero red sm" data-id="${t.id}" aria-label="Excluir ${esc(t.nome)}">
          <i class="bi bi-trash"></i> Excluir
        </button>
      </td>
    </tr>`).join('');
}

// Clique em "Excluir": abre o modal de confirmação
corpo.addEventListener('click', e => {
  const botao = e.target.closest('button[data-id]');
  if (!botao) return;

  idExcluir = botao.dataset.id;
  document.getElementById('nomeExcluir').textContent = Tarefas.buscar(idExcluir)?.nome || '';
  modal.show();
});

// Confirmação: remove o registro e atualiza a tabela
document.getElementById('confirmaExcluir').addEventListener('click', () => {
  Tarefas.excluir(idExcluir);
  modal.hide();
  renderizar();
  mostrarAviso('excluida');
});

renderizar();
mostrarAviso(new URLSearchParams(location.search).get('msg'));
history.replaceState(null, '', 'tarefas.html');