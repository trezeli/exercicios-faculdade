/**
 * mask.js — máscara de input genérica e reutilizável (sem dependências).
 *
 * Tokens do padrão:
 *   9  -> um dígito (0-9)
 *   A  -> uma letra (A-Z, a-z, acentuadas)
 *   S  -> letra ou dígito
 *   qualquer outro caractere é literal (ex.: . - / ( ) espaço)
 *
 * Uso 1 (HTML):  <input data-mask="999.999.999-99">
 * Uso 2 (JS):    Mask.attach(elemento, '99999-999');
 * Vários padrões separados por "|" escolhem o mais curto que comporta o valor:
 *                data-mask="(99) 9999-9999|(99) 99999-9999"
 *
 * Mantém data-complete="true|false" no input e dispara o evento
 * "mask:complete" quando o padrão é totalmente preenchido.
 */
(function (global) {
  'use strict';

  var TOKENS = {
    '9': /[0-9]/,
    'A': /[A-Za-zÀ-ÿ]/,
    'S': /[A-Za-z0-9À-ÿ]/
  };
  var ALNUM = /[0-9A-Za-zÀ-ÿ]/;

  function capacity(pattern) {
    var n = 0;
    for (var i = 0; i < pattern.length; i++) if (TOKENS[pattern[i]]) n++;
    return n;
  }

  /** Remove tudo que não é letra/dígito. */
  function unmask(value) {
    return String(value || '').replace(/[^0-9A-Za-zÀ-ÿ]/g, '');
  }

  /** Entre vários padrões, escolhe o primeiro que comporta a quantidade de caracteres. */
  function pickPattern(patterns, rawLength) {
    for (var i = 0; i < patterns.length; i++) {
      if (capacity(patterns[i]) >= rawLength) return patterns[i];
    }
    return patterns[patterns.length - 1];
  }

  /** Aplica um único padrão a um valor. */
  function format(value, pattern) {
    var raw = unmask(value), out = '', r = 0;
    for (var i = 0; i < pattern.length; i++) {
      var p = pattern[i];
      if (TOKENS[p]) {
        while (r < raw.length && !TOKENS[p].test(raw[r])) r++;
        if (r >= raw.length) break;
        out += raw[r++];
      } else {
        if (r >= raw.length) break;   // não deixa literal sobrando no fim (permite apagar)
        out += p;
      }
    }
    return out;
  }

  function countRaw(str, end) {
    return unmask(str.slice(0, end)).length;
  }

  function caretAfter(formatted, count) {
    if (count === 0) return 0;
    var c = 0;
    for (var i = 0; i < formatted.length; i++) {
      if (ALNUM.test(formatted[i])) c++;
      if (c === count) return i + 1;
    }
    return formatted.length;
  }

  /** Liga a máscara a um input. */
  function attach(input, maskDefinition) {
    if (!input || input.__maskAttached) return;
    input.__maskAttached = true;

    var patterns = String(maskDefinition).split('|');
    var longest = patterns.reduce(function (a, b) { return a.length >= b.length ? a : b; });

    input.setAttribute('maxlength', longest.length);
    input.setAttribute('inputmode', /^[9\W]+$/.test(longest) ? 'numeric' : 'text');
    if (!input.placeholder) {
      input.placeholder = longest.replace(/9/g, '0').replace(/A/g, 'a').replace(/S/g, 'x');
    }

    function run() {
      var before = input.value;
      var caret = input.selectionStart == null ? before.length : input.selectionStart;
      var atEnd = caret >= before.length;
      var pattern = pickPattern(patterns, unmask(before).length);
      var after = format(before, pattern);

      if (after !== before) {
        var count = countRaw(before, caret);
        input.value = after;
        if (!atEnd && document.activeElement === input) {
          var pos = caretAfter(after, count);
          input.setSelectionRange(pos, pos);
        }
      }

      var complete = after.length > 0 && unmask(after).length === capacity(pattern);
      var was = input.dataset.complete === 'true';
      input.dataset.complete = complete ? 'true' : 'false';
      if (complete && !was) input.dispatchEvent(new CustomEvent('mask:complete', { bubbles: true }));
    }

    input.addEventListener('input', run);
    input.addEventListener('blur', run);
    run();
  }

  /** Procura todos os [data-mask] dentro de um contêiner. */
  function init(root) {
    (root || document).querySelectorAll('[data-mask]').forEach(function (el) {
      attach(el, el.getAttribute('data-mask'));
    });
  }

  /** Reaplica a máscara após alterar o valor por código (ex.: reset do formulário). */
  function refresh(input) {
    input.dispatchEvent(new Event('input'));
  }

  global.Mask = { attach: attach, init: init, format: format, unmask: unmask, refresh: refresh };
})(window);
