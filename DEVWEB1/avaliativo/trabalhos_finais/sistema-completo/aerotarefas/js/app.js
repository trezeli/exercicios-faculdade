// Camada de dados: CRUD usando localStorage
const CHAVE = 'aerotarefas.v1';

const Tarefas = {
  todas() {
    try {
      return JSON.parse(localStorage.getItem(CHAVE)) || [];
    } catch {
      return [];
    }
  },

  _gravar(lista) {
    localStorage.setItem(CHAVE, JSON.stringify(lista));
  },

  buscar(id) {
    return this.todas().find(t => t.id === id);
  },

  salvar(tarefa) {
    const lista = this.todas();

    if (tarefa.id) {
      // Edição: substitui o registro existente
      const i = lista.findIndex(x => x.id === tarefa.id);
      if (i >= 0) lista[i] = tarefa;
      else lista.push(tarefa);
    } else {
      // Novo registro: gera um id único
      tarefa.id = Date.now().toString(36) + Math.random().toString(36).slice(2, 6);
      lista.push(tarefa);
    }

    this._gravar(lista);
  },

  excluir(id) {
    this._gravar(this.todas().filter(t => t.id !== id));
  }
};

const PRIORIDADES = { alta: 'Alta', media: 'Média', baixa: 'Baixa' };

// Formata a data no padrão brasileiro (dd/mm/aaaa hh:mm)
const formatarData = s =>
  s ? new Date(s).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '-';

// Escapa HTML para evitar que o texto digitado vire código
const esc = s =>
  String(s).replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[c]));

// Tarefas de exemplo na primeira visita
if (localStorage.getItem(CHAVE) === null) {
  const daqui = dias => {
    const d = new Date(Date.now() + dias * 864e5);
    d.setMinutes(0, 0, 0);
    return new Date(d - d.getTimezoneOffset() * 6e4).toISOString().slice(0, 16);
  };

  Tarefas._gravar([
    {
      id: 'ex1',
      nome: 'Entregar atividade de Bootstrap',
      descricao: 'Compactar a pasta do projeto e enviar o .zip.',
      prioridade: 'alta',
      entrega: daqui(1)
    },
    {
      id: 'ex2',
      nome: 'Estudar para a prova',
      descricao: 'Revisar HTML, CSS e JavaScript.',
      prioridade: 'media',
      entrega: daqui(4)
    },
    {
      id: 'ex3',
      nome: 'Organizar a mesa',
      descricao: 'Separar os materiais da semana.',
      prioridade: 'baixa',
      entrega: daqui(7)
    }
  ]);
}