import { api } from '../api.js';
import { esc, icon, toast, confirmar, sanear, fechaGuia, debounce } from '../ui.js';

const POR_PAGINA = 5;

export default async function render({ el, params }) {
  const st = { q: '', pagina: 1 };
  let guias = [], sel = null;

  el.innerHTML = `
    <div class="page-head"><div><h1>Guías</h1></div>
      <button class="btn btn--primary" data-nueva>${icon('plus')} Nueva guía</button></div>
    <div class="guias-grid">
      <section class="card"><div class="lib__head"><h2>Guías</h2><span data-count></span></div>
        <div class="lib__tools"><div class="input-wrap">${icon('search')}<input class="input input--search" type="search" placeholder="Buscar" data-q aria-label="Buscar guías"></div></div>
        <ul class="lib__list" data-lista></ul>
        <div class="card__foot"><span data-info></span><div class="pager" data-pager></div></div></section>
      <section class="card" data-editor></section>
    </div>`;
  const $ = (s) => el.querySelector(s);

  async function cargarLista(mantener) {
    guias = await api.guias.listar({ q: st.q });
    const pos = mantener ? guias.findIndex((g) => g.id === mantener) : -1;
    if (pos >= 0) st.pagina = Math.floor(pos / POR_PAGINA) + 1;
    st.pagina = Math.min(st.pagina, Math.max(1, Math.ceil(guias.length / POR_PAGINA)));
    pintarLista();
  }

  function pintarLista() {
    const total = guias.length, paginas = Math.max(1, Math.ceil(total / POR_PAGINA));
    const ini = (st.pagina - 1) * POR_PAGINA;
    $('[data-count]').textContent = `${total} guías`;
    $('[data-lista]').innerHTML = total ? guias.slice(ini, ini + POR_PAGINA).map((g) => `<li><button class="lib__item ${sel?.id === g.id ? 'is-active' : ''}" data-id="${g.id}">
        ${icon('book')}<span><strong>${esc(g.titulo)}</strong><small>${esc(fechaGuia(g.fechaActualizacion))}</small></span></button></li>`).join('')
      : '<li class="empty">No hay guías que coincidan.</li>';
    $('[data-info]').textContent = total ? `Mostrando ${ini + 1}–${Math.min(ini + POR_PAGINA, total)} de ${total} guías` : '';
    $('[data-pager]').innerHTML = paginas <= 1 ? '' : `<button data-p="${st.pagina - 1}" ${st.pagina === 1 ? 'disabled' : ''} aria-label="Anterior">${icon('left')}</button>`
      + Array.from({ length: paginas }, (_, i) => `<button data-p="${i + 1}" class="${i + 1 === st.pagina ? 'is-active' : ''}">${i + 1}</button>`).join('')
      + `<button data-p="${st.pagina + 1}" ${st.pagina === paginas ? 'disabled' : ''} aria-label="Siguiente">${icon('right')}</button>`;
  }

  function pintarEditor() {
    const ed = $('[data-editor]');
    if (!sel) { ed.innerHTML = '<div class="empty">No hay una guía seleccionada</div>'; return; }
    const nueva = sel.id == null;
    ed.innerHTML = `
      <div class="editor__head"><div><h2>${nueva ? 'Nueva guía' : 'Editar guía'}</h2>
        <p>${nueva ? '' : esc(fechaGuia(sel.fechaActualizacion))}</p></div></div>
      <div class="editor__body">
        <div class="field"><label for="g-titulo">Título de la guía *</label><input id="g-titulo" class="input" maxlength="120" value="${esc(sel.titulo)}"></div>
        <div class="field"><label>Contenido *</label><div class="rte">
          <div class="rte__bar">
            <select data-bloque aria-label="Formato de bloque"><option value="" disabled selected>Formato</option><option value="p">Texto normal</option><option value="h2">Título</option><option value="h3">Subtítulo</option></select><span class="rte__sep"></span>
            <button type="button" class="rte__btn" data-cmd="bold" aria-label="Negrita"><b>B</b></button>
            <button type="button" class="rte__btn" data-cmd="italic" aria-label="Cursiva"><i>I</i></button>
            <button type="button" class="rte__btn" data-cmd="underline" aria-label="Subrayado"><u>U</u></button><span class="rte__sep"></span>
            <button type="button" class="rte__btn" data-cmd="insertOrderedList" aria-label="Lista numerada">${icon('olist')}</button>
            <button type="button" class="rte__btn" data-link aria-label="Insertar enlace">${icon('link')}</button>
            </div>
          <div class="rte__area rich" data-area contenteditable="true" role="textbox" aria-multiline="true" aria-label="Contenido de la guía"></div></div></div>
        <p class="error-text" data-error role="alert" hidden></p>
      </div>
      <div class="editor__foot">${nueva ? '<span></span>' : `<button class="btn btn--danger-text" data-eliminar>${icon('trash')} Eliminar guía</button>`}
        <div class="right"><button class="btn" data-cancelar>Cancelar</button><button class="btn btn--primary" data-guardar>Guardar cambios</button></div></div>`;
    const area = ed.querySelector('[data-area]');
    area.innerHTML = sanear(sel.contenido);
    ed.querySelectorAll('[data-cmd]').forEach((b) => {
      b.addEventListener('mousedown', (e) => e.preventDefault());
      b.addEventListener('click', () => { area.focus(); document.execCommand(b.dataset.cmd); });
    });
    let seleccion = null;
    ed.querySelector('[data-bloque]').addEventListener('mousedown', () => {
      const actual = window.getSelection();
      if (actual.rangeCount && area.contains(actual.anchorNode)) seleccion = actual.getRangeAt(0).cloneRange();
    });
    ed.querySelector('[data-bloque]').addEventListener('change', (e) => {
      area.focus();
      if (seleccion){ const actual = window.getSelection(); actual.removeAllRanges(); actual.addRange(seleccion); }
      if (e.target.value === 'p'){
        const niveles = area.querySelectorAll('ol, ul').length;
        for (let i = 0; i < niveles; i++){
          if (document.queryCommandState('insertOrderedList')) document.execCommand('insertOrderedList');
          else if (document.queryCommandState('insertUnorderedList')) document.execCommand('insertUnorderedList');
          else break;
        }
      }
      document.execCommand('formatBlock', false, e.target.value);
      e.target.value = '';
    });
    area.addEventListener('keydown', (e) => {
      if (e.key !== 'Backspace' && e.key !== 'Enter') return;
      const actual = window.getSelection();
      const item = actual.anchorNode?.parentElement?.closest('li');
      if (!actual.isCollapsed || !item || !area.contains(item)) return;
      const antes = actual.getRangeAt(0).cloneRange();
      antes.selectNodeContents(item);
      antes.setEnd(actual.anchorNode, actual.anchorOffset);
      if (!item.textContent.trim() || (e.key === 'Backspace' && !antes.toString())){
        e.preventDefault();
        document.execCommand('outdent');
      }
    });
    area.addEventListener('input', () => {
      if (!area.textContent.trim() && area.querySelector('ol, ul')){
        area.innerHTML = '<p><br></p>';
        const rango = document.createRange();
        rango.selectNodeContents(area.firstChild);
        rango.collapse(true);
        const actual = window.getSelection();
        actual.removeAllRanges();
        actual.addRange(rango);
      }
    });
    area.addEventListener('paste', (e) => {
      e.preventDefault();
      const html = e.clipboardData.getData('text/html');
      document.execCommand(html ? 'insertHTML' : 'insertText', false, html ? sanear(html) : e.clipboardData.getData('text/plain'));
    });
    ed.querySelector('[data-link]').addEventListener('mousedown', (e) => e.preventDefault());
    ed.querySelector('[data-link]').addEventListener('click', () => {
      const url = prompt('Dirección del enlace (https://…)');
      if (!url) return;
      if (!/^https?:\/\//i.test(url)) { toast('El enlace debe empezar por http:// o https://', 'error'); return; }
      area.focus(); document.execCommand('createLink', false, url);
    });
    ed.querySelector('[data-cancelar]').addEventListener('click', () => {
      sel = sel.id == null ? null : guias.find((g) => g.id === sel.id) || null; pintarEditor(); pintarLista();
    });
    ed.querySelector('[data-eliminar]')?.addEventListener('click', async () => {
      if (!await confirmar({ titulo: 'Eliminar guía', texto: `Se eliminará «${sel.titulo}».`, aceptar: 'Eliminar', peligro: true })) return;
      try { await api.guias.eliminar(sel.id); sel = null; toast('Guía eliminada', 'ok'); await cargarLista(); pintarEditor(); window.dispatchEvent(new Event('sau:cambio')); }
      catch (e) { toast(e.message, 'error'); }
    });
    ed.querySelector('[data-guardar]').addEventListener('click', async (ev) => {
      const err = ed.querySelector('[data-error]');
      const datos = { titulo: ed.querySelector('#g-titulo').value.trim(), contenido: sanear(area.innerHTML) };
      if (datos.titulo.length < 3) { err.textContent = 'El título es obligatorio (mínimo 3 caracteres)'; err.hidden = false; return; }
      err.hidden = true; ev.currentTarget.disabled = true;
      try {
        const g = sel.id == null ? await api.guias.crear(datos) : await api.guias.actualizar(sel.id, datos);
        sel = g; toast('Guía guardada', 'ok'); await cargarLista(g.id); pintarEditor(); window.dispatchEvent(new Event('sau:cambio'));
      } catch (e) { err.textContent = e.message; err.hidden = false; ev.currentTarget.disabled = false; }
    });
  }
  $('[data-q]').addEventListener('input', debounce((e) => { st.q = e.target.value.trim(); st.pagina = 1; cargarLista().catch((x) => toast(x.message, 'error')); }, 280));
  $('[data-pager]').addEventListener('click', (e) => { const b = e.target.closest('button[data-p]'); if (b && !b.disabled) { st.pagina = Number(b.dataset.p); pintarLista(); } });
  $('[data-lista]').addEventListener('click', (e) => {
    const b = e.target.closest('[data-id]'); if (!b) return;
    sel = { ...guias.find((g) => g.id === Number(b.dataset.id)) }; pintarLista(); pintarEditor();
  });
  $('[data-nueva]')?.addEventListener('click', () => {
    sel = { id: null, titulo: '', contenido: '' };
    pintarLista(); pintarEditor(); $('#g-titulo')?.focus();
  });

  await cargarLista();
  const pedida = params[0] ? guias.find((g) => g.id === Number(params[0])) : null;
  sel = pedida ? { ...pedida } : guias[0] ? { ...guias[0] } : null;
  if (pedida) await cargarLista(pedida.id);
  pintarLista();
  pintarEditor();
}
