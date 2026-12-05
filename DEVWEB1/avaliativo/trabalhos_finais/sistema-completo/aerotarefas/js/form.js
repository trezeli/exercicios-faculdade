const form = document.getElementById('form');
const id = new URLSearchParams(location.search).get('id');
const atual = id ? Tarefas.buscar(id) : null;

// Id inválido: volta para a listagem
if (id && !atual) {
  location.replace('tarefas.html');
}

// Modo edição: preenche os campos com os dados da tarefa
if (atual) {
  document.getElementById('titulo').textContent = 'Editar tarefa';
  document.title = 'Editar tarefa | AeroTarefas';

  ['nome', 'descricao', 'prioridade', 'entrega'].forEach(campo => {
    document.getElementById(campo).value = atual[campo];
  });
}

form.addEventListener('submit', e => {
  e.preventDefault();
  form.classList.add('was-validated');

  if (!form.checkValidity()) return;

  const valor = campo => document.getElementById(campo).value.trim();

  Tarefas.salvar({
    id: atual ? atual.id : null,
    nome: valor('nome'),
    descricao: valor('descricao'),
    prioridade: valor('prioridade'),
    entrega: valor('entrega')
  });

  location.href = 'tarefas.html?msg=' + (atual ? 'editada' : 'criada');
});