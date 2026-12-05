/* editor.js — editor de texto formatado (rich text) para a carta de apresentação */
(function () {
  'use strict';

  var MAX = 1500, MIN = 100;
  var editor = document.getElementById('editor');
  var output = document.getElementById('cartaHtml');
  var counter = document.getElementById('counter');
  var toolbar = document.getElementById('toolbar');
  var box = document.getElementById('editorBox');
  var saved = null;

  function textLength() { return editor.innerText.replace(/\n$/, '').length; }

  function sync() {
    if (!editor.textContent.trim()) editor.innerHTML = '';
    output.value = editor.innerHTML;
    var n = textLength();
    counter.textContent = n + ' / ' + MAX;
    counter.classList.toggle('is-low', n > 0 && n < MIN);
    document.dispatchEvent(new CustomEvent('form:change'));
  }

  /* A seleção é guardada porque os seletores de cor tiram o foco do editor */
  function saveRange() {
    var s = window.getSelection();
    if (s.rangeCount && editor.contains(s.anchorNode)) saved = s.getRangeAt(0).cloneRange();
  }
  function restoreRange() {
    editor.focus();
    if (saved) {
      var s = window.getSelection();
      s.removeAllRanges();
      s.addRange(saved);
    }
  }

  function exec(cmd, value) {
    restoreRange();
    document.execCommand('styleWithCSS', false, true);
    document.execCommand(cmd, false, value == null ? null : value);
    saveRange();
    sync();
    updateState();
  }

  function updateState() {
    toolbar.querySelectorAll('button[data-cmd]').forEach(function (b) {
      var cmd = b.dataset.cmd;
      if (/^(undo|redo|removeFormat|createLink)$/.test(cmd)) return;
      var on = false;
      try { on = document.queryCommandState(cmd); } catch (e) {}
      b.classList.toggle('is-on', on);
      b.setAttribute('aria-pressed', on);
    });
  }

  /* Botões */
  toolbar.addEventListener('mousedown', function (e) {
    if (e.target.closest('button')) e.preventDefault();   // mantém a seleção no texto
  });
  toolbar.addEventListener('click', function (e) {
    var btn = e.target.closest('button[data-cmd]');
    if (!btn) return;
    if (btn.dataset.cmd === 'createLink') {
      var url = window.prompt('Endereço do link (https://...)');
      if (url) exec('createLink', /^https?:\/\//.test(url) ? url : 'https://' + url);
      return;
    }
    exec(btn.dataset.cmd);
  });

  /* Fonte e tamanho */
  document.getElementById('fontFamily').addEventListener('mousedown', saveRange);
  document.getElementById('fontSize').addEventListener('mousedown', saveRange);
  document.getElementById('fontFamily').addEventListener('change', function () { exec('fontName', this.value); });
  document.getElementById('fontSize').addEventListener('change', function () { exec('fontSize', this.value); });

  /* Cores do texto e do fundo */
  var fg = document.getElementById('fgColor'), bg = document.getElementById('bgColor');
  var fgGlyph = document.getElementById('fgGlyph'), bgGlyph = document.getElementById('bgGlyph');
  fgGlyph.style.setProperty('--c', fg.value);
  bgGlyph.style.setProperty('--c', bg.value);
  [fg, bg].forEach(function (el) {
    el.addEventListener('mousedown', saveRange);
    el.addEventListener('focus', saveRange);
  });
  fg.addEventListener('input', function () { fgGlyph.style.setProperty('--c', fg.value); exec('foreColor', fg.value); });
  bg.addEventListener('input', function () { bgGlyph.style.setProperty('--c', bg.value); exec('hiliteColor', bg.value); });

  /* Colar sempre como texto simples, para não trazer estilos de outros sites */
  editor.addEventListener('paste', function (e) {
    e.preventDefault();
    var text = (e.clipboardData || window.clipboardData).getData('text/plain');
    var room = MAX - textLength();
    if (room > 0) document.execCommand('insertText', false, text.slice(0, room));
  });

  /* Limite de caracteres */
  editor.addEventListener('beforeinput', function (e) {
    if (/^insert/.test(e.inputType) && e.inputType !== 'insertFromPaste' && textLength() >= MAX) e.preventDefault();
  });

  editor.addEventListener('input', sync);
  editor.addEventListener('focus', function () { box.classList.add('is-focus'); });
  editor.addEventListener('blur', function () { box.classList.remove('is-focus'); });
  document.addEventListener('selectionchange', function () {
    if (document.activeElement === editor) { saveRange(); updateState(); }
  });

  /* API usada pelo app.js */
  window.RichEditor = {
    length: textLength,
    min: MIN,
    html: function () { return editor.innerHTML; },
    clear: function () { editor.innerHTML = ''; saved = null; sync(); },
    focus: function () { editor.focus(); }
  };

  sync();
})();
