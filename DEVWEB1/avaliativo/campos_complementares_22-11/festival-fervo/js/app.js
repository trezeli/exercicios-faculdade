/* app.js — validação, progresso das etapas e resumo do envio */
(function () {
  'use strict';

  Mask.init();   // aplica mask.js em todos os campos com data-mask

  var form = document.getElementById('form');
  var $ = function (id) { return document.getElementById(id); };

  /* ---------- Validadores ---------- */
  function validCPF(cpf) {
    var d = Mask.unmask(cpf);
    if (d.length !== 11 || /^(\d)\1+$/.test(d)) return false;
    for (var t = 9; t < 11; t++) {
      var sum = 0;
      for (var i = 0; i < t; i++) sum += Number(d[i]) * (t + 1 - i);
      var dv = (sum * 10) % 11 % 10;
      if (dv !== Number(d[t])) return false;
    }
    return true;
  }

  function validDate(v) {
    var m = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(v);
    if (!m) return false;
    var d = +m[1], mo = +m[2], y = +m[3];
    var dt = new Date(y, mo - 1, d);
    var ok = dt.getFullYear() === y && dt.getMonth() === mo - 1 && dt.getDate() === d;
    return ok && y >= 1900 && dt <= new Date();
  }

  var rules = {
    artista:    function (v) { return v.trim().length >= 2 || 'Informe o nome artístico ou da banda.'; },
    nome:       function (v) { return v.trim().split(/\s+/).length >= 2 || 'Informe nome e sobrenome do responsável.'; },
    cpf:        function (v, el) { return el.dataset.complete !== 'true' ? 'Digite os 11 números do CPF.' : (validCPF(v) || 'Este CPF não é válido. Confira os números.'); },
    nascimento: function (v, el) { return el.dataset.complete !== 'true' ? 'Use o formato dd/mm/aaaa.' : (validDate(v) || 'Esta data não existe. Confira dia, mês e ano.'); },
    celular:    function (v, el) { return el.dataset.complete === 'true' || 'Digite o DDD e o número completo.'; },
    cep:        function (v, el) { return el.dataset.complete === 'true' || 'O CEP tem 8 números.'; },
    email:      function (v) { return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v.trim()) || 'Digite um e-mail válido, como voce@exemplo.com.'; }
  };

  function check(name, show) {
    var el = form.elements[name];
    var res = rules[name](el.value, el);
    var ok = res === true;
    if (show) {
      var field = el.closest('.field');
      field.classList.toggle('has-error', !ok);
      field.classList.toggle('is-valid', ok);
      field.querySelector('.msg').textContent = ok ? '' : res;
      el.setAttribute('aria-invalid', String(!ok));
    }
    return ok;
  }

  Object.keys(rules).forEach(function (name) {
    var el = form.elements[name];
    el.addEventListener('blur', function () { if (el.value) check(name, true); });
    el.addEventListener('input', function () {
      if (el.closest('.field').classList.contains('has-error')) check(name, true);
      refresh();
    });
  });

  /* ---------- Progresso nas etapas ---------- */
  function stepState() {
    return {
      dados: Object.keys(rules).every(function (n) { return check(n, false); }),
      carta: RichEditor.length() >= RichEditor.min,
      docs: Uploader.ready() >= 1 && !Uploader.pending()
    };
  }

  function refresh() {
    var st = stepState(), done = 0;
    Object.keys(st).forEach(function (k) {
      var li = document.querySelector('#steps [data-step="' + k + '"]');
      li.classList.toggle('is-done', st[k]);
      if (st[k]) done++;
    });
    $('progressFill').style.width = (done / 3 * 100) + '%';
    $('progressText').textContent = done + ' de 3 etapas concluídas';
  }
  document.addEventListener('form:change', refresh);
  document.addEventListener('mask:complete', refresh);

  /* ---------- Envio ---------- */
  function strip(html) {
    var d = document.createElement('div');
    d.innerHTML = html;
    return d.textContent;
  }

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    var firstBad = null;

    Object.keys(rules).forEach(function (n) {
      if (!check(n, true) && !firstBad) firstBad = form.elements[n];
    });

    var cartaOk = RichEditor.length() >= RichEditor.min;
    $('cartaMsg').textContent = cartaOk ? '' : 'Escreva pelo menos ' + RichEditor.min + ' caracteres na biografia.';
    if (!cartaOk && !firstBad) firstBad = $('editor');

    var docsOk = Uploader.ready() >= 1 && !Uploader.pending();
    var docsMsg = $('docsMsg');
    if (!docsOk) {
      docsMsg.textContent = Uploader.pending() ? 'Aguarde o envio dos arquivos terminar.' : 'Adicione pelo menos um arquivo de divulgação.';
      docsMsg.classList.add('is-on');
      if (!firstBad) firstBad = $('fileInput');
    }

    if (firstBad) {
      var target = firstBad.closest('.panel') || firstBad;
      target.scrollIntoView({ behavior: 'smooth', block: 'start' });
      setTimeout(function () { firstBad.focus({ preventScroll: true }); }, 350);
      return;
    }

    var rows = [
      ['Artista', form.artista.value],
      ['Responsável', form.nome.value],
      ['CPF', form.cpf.value],
      ['Nascimento', form.nascimento.value],
      ['Celular', form.celular.value],
      ['CEP', form.cep.value],
      ['E-mail', form.email.value],
      ['Biografia', RichEditor.length() + ' caracteres, com formatação'],
      ['Material', Uploader.names().join(', ')]
    ];
    var dl = $('resumoLista');
    dl.innerHTML = '';
    rows.forEach(function (r) {
      var dt = document.createElement('dt'), dd = document.createElement('dd');
      dt.textContent = r[0];
      dd.textContent = r[1];
      dl.appendChild(dt);
      dl.appendChild(dd);
    });
    $('resumo').showModal();
    console.log('Biografia (HTML):', $('cartaHtml').value, '| Texto puro:', strip($('cartaHtml').value));
  });

  $('carta').addEventListener('input', function () {
    if (RichEditor.length() >= RichEditor.min) $('cartaMsg').textContent = '';
  });
  document.addEventListener('form:change', function () {
    if (Uploader.ready() > 0) $('docsMsg').classList.remove('is-on');
  });

  /* ---------- Limpar tudo ---------- */
  form.addEventListener('reset', function () {
    setTimeout(function () {
      form.querySelectorAll('.field').forEach(function (f) {
        f.classList.remove('has-error', 'is-valid');
        f.querySelector('.msg').textContent = '';
      });
      form.querySelectorAll('[data-mask]').forEach(Mask.refresh);
      RichEditor.clear();
      Uploader.clear();
      $('cartaMsg').textContent = '';
      refresh();
    }, 0);
  });

  /* Destaca no menu lateral a etapa visível */
  var links = document.querySelectorAll('#steps li');
  if ('IntersectionObserver' in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (en) {
        if (en.isIntersecting) {
          links.forEach(function (li) { li.classList.toggle('is-current', '#' + en.target.id === li.querySelector('a').getAttribute('href')); });
        }
      });
    }, { rootMargin: '-35% 0px -55% 0px' });
    document.querySelectorAll('.panel').forEach(function (p) { io.observe(p); });
  }

  refresh();
})();
