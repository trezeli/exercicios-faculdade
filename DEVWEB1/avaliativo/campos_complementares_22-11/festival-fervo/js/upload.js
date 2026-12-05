/* upload.js — área de arrastar e soltar (somente front-end: o envio é simulado) */
(function () {
  'use strict';

  var MAX_SIZE = 10 * 1024 * 1024, MAX_FILES = 6;
  var ALLOWED = ['application/pdf', 'image/jpeg', 'image/png', 'audio/mpeg'];

  var zone = document.getElementById('dropzone');
  var input = document.getElementById('fileInput');
  var list = document.getElementById('fileList');
  var title = document.getElementById('dzTitle');
  var msg = document.getElementById('docsMsg');
  var items = [];      // { id, file, progress, done, url, timer }
  var uid = 0, depth = 0;

  function fmtSize(b) {
    if (b < 1024) return b + ' B';
    if (b < 1048576) return (b / 1024).toFixed(0) + ' KB';
    return (b / 1048576).toFixed(1).replace('.', ',') + ' MB';
  }
  function ext(name) { var m = /\.([^.]+)$/.exec(name); return m ? m[1].toUpperCase() : 'ARQ'; }
  function say(text) { msg.textContent = text || ''; msg.classList.toggle('is-on', !!text); }
  function changed() { document.dispatchEvent(new CustomEvent('form:change')); }

  function validate(file) {
    var okType = ALLOWED.indexOf(file.type) > -1 || /\.(pdf|jpe?g|png|mp3)$/i.test(file.name);
    if (!okType) return '“' + file.name + '” não é PDF, JPG, PNG ou MP3.';
    if (file.size > MAX_SIZE) return '“' + file.name + '” passa de 10 MB (' + fmtSize(file.size) + ').';
    if (items.some(function (i) { return i.file.name === file.name && i.file.size === file.size; })) {
      return '“' + file.name + '” já foi adicionado.';
    }
    return null;
  }

  function addFiles(files) {
    var errors = [];
    Array.prototype.forEach.call(files, function (file) {
      if (items.length >= MAX_FILES) { errors.push('Limite de ' + MAX_FILES + ' arquivos atingido.'); return; }
      var err = validate(file);
      if (err) { errors.push(err); return; }
      var item = {
        id: ++uid, file: file, progress: 0, done: false,
        url: file.type.indexOf('image/') === 0 ? URL.createObjectURL(file) : null
      };
      items.push(item);
      simulateUpload(item);
    });
    say(errors.filter(function (e, i) { return errors.indexOf(e) === i; }).join(' '));
    render();
    input.value = '';
    changed();
  }

  /* Progresso simulado: em um projeto real, troque por fetch/XMLHttpRequest */
  function simulateUpload(item) {
    item.timer = setInterval(function () {
      item.progress = Math.min(100, item.progress + 6 + Math.random() * 14);
      if (item.progress >= 100) { item.done = true; clearInterval(item.timer); changed(); }
      updateRow(item);
    }, 160);
  }

  function remove(id) {
    var i = items.findIndex(function (x) { return x.id === id; });
    if (i < 0) return;
    clearInterval(items[i].timer);
    if (items[i].url) URL.revokeObjectURL(items[i].url);
    items.splice(i, 1);
    say('');
    render();
    changed();
  }

  function render() {
    list.innerHTML = '';
    items.forEach(function (item) {
      var li = document.createElement('li');
      li.className = 'file';
      li.dataset.id = item.id;
      li.innerHTML =
        (item.url
          ? '<img class="file__thumb" src="' + item.url + '" alt="">'
          : '<span class="file__thumb file__thumb--ext">' + ext(item.file.name) + '</span>') +
        '<div class="file__body">' +
          '<p class="file__name"></p>' +
          '<div class="file__bar"><span></span></div>' +
          '<p class="file__meta"></p>' +
        '</div>' +
        '<button type="button" class="file__remove" aria-label="Remover arquivo">' +
          '<svg viewBox="0 0 18 18"><path d="M4 4l10 10M14 4L4 14"/></svg></button>';
      li.querySelector('.file__name').textContent = item.file.name;   // textContent evita injeção de HTML
      li.querySelector('.file__remove').addEventListener('click', function () { remove(item.id); });
      list.appendChild(li);
      updateRow(item);
    });
    title.textContent = items.length ? 'Arraste mais arquivos para cá' : 'Arraste os arquivos para cá';
  }

  function updateRow(item) {
    var li = list.querySelector('[data-id="' + item.id + '"]');
    if (!li) return;
    li.querySelector('.file__bar span').style.width = item.progress + '%';
    li.classList.toggle('is-done', item.done);
    li.querySelector('.file__meta').textContent =
      fmtSize(item.file.size) + ' · ' + (item.done ? 'Enviado' : 'Enviando ' + Math.round(item.progress) + '%');
  }

  /* Arrastar e soltar */
  zone.addEventListener('dragenter', function (e) { e.preventDefault(); depth++; zone.classList.add('is-over'); });
  zone.addEventListener('dragover', function (e) { e.preventDefault(); zone.classList.add('is-over'); });
  zone.addEventListener('dragleave', function () {
    depth = Math.max(0, depth - 1);
    if (!depth) zone.classList.remove('is-over');
  });
  zone.addEventListener('drop', function (e) {
    e.preventDefault();
    depth = 0;
    zone.classList.remove('is-over');
    if (e.dataTransfer && e.dataTransfer.files.length) addFiles(e.dataTransfer.files);
  });
  /* Evita que soltar um arquivo fora da área o abra no navegador */
  ['dragover', 'drop'].forEach(function (t) {
    window.addEventListener(t, function (e) { if (!zone.contains(e.target)) e.preventDefault(); });
  });

  input.addEventListener('change', function () { if (input.files.length) addFiles(input.files); });

  window.Uploader = {
    ready: function () { return items.filter(function (i) { return i.done; }).length; },
    pending: function () { return items.some(function (i) { return !i.done; }); },
    names: function () { return items.map(function (i) { return i.file.name; }); },
    clear: function () { items.slice().forEach(function (i) { remove(i.id); }); say(''); }
  };
})();
