import { api } from '../api.js';
import { referencia, esc, icon, badgeEstado, prioridad, relativo, debounce, ETIQUETA_PRIORIDAD } from '../ui.js';

function paginas(actual, total) {
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1);
  const set = new Set([1, 2, total - 1, total, actual - 1, actual, actual + 1]);
  const lista = [...set].filter((n) => n >= 1 && n <= total).sort((a, b) => a - b);
  return lista.flatMap((n, i) => (i && n - lista[i - 1] > 1 ? ['…', n] : [n]));
}

const fila = (i) => `<tr class="is-click" data-id="${i.id}">
  <td class="cod"><a href="#/incidentes/${i.id}">${referencia(i.id)}</a></td>
  <td><div class="asunto">${esc(i.falla)}</div><div class="sub">${esc(i.autorNombre)} · ${esc(i.parkingNombre)}</div></td>
  <td>${badgeEstado(i.estado)}</td><td>${prioridad(i.prioridad)}</td><td class="mute">${esc(relativo(i.fechaActualizacion))}</td></tr>`;

export async function montarTabla(host, { tamano = 5, titulo = 'Incidentes recientes', verTodas = false, q = '' } = {}) {
  const cat = await api.catalogos();
  const st = { vista: 'todos', q, prioridad: '', pagina: 1 };
  host.innerHTML = `<div class="card">
    <div class="card__head"><h2>${esc(titulo)}</h2>${verTodas ? `<a class="btn--link" style="display:inline-flex;gap:6px;align-items:center;font-size:12.5px" href="#/incidentes">Ver todos ${icon('next')}</a>` : ''}</div>
    <div class="tabs" role="tablist">
      <button class="tab is-active" role="tab" data-vista="todos">Todos <span class="pill" data-total>…</span></button>
      <button class="tab" role="tab" data-vista="abiertos">Abiertos</button>
      <button class="tab" role="tab" data-vista="cerrados">Cerrados</button>
    </div>
    <div class="toolbar">
      <div class="input-wrap">${icon('search')}<input class="input input--search" type="search" placeholder="Buscar" value="${esc(q)}" data-q aria-label="Buscar incidentes"></div>
      <button class="btn" data-filtros aria-expanded="false">${icon('filter')} Filtros</button>
    </div>
    <div class="filtros" data-panel hidden>
      <div class="field"><label>Prioridad</label><select class="select" data-prio><option value="">Todas</option>${cat.prioridades.map((p) => `<option value="${esc(p)}">${esc(ETIQUETA_PRIORIDAD[p])}</option>`).join('')}</select></div>
      <div class="field" style="flex:0;justify-content:flex-end"><button class="btn" data-limpiar>Limpiar</button></div>
    </div>
    <div class="table-wrap"><table class="tabla">
      <thead><tr><th>Incidente</th><th>Falla</th><th>Estado</th><th>Prioridad</th><th>Actualizado</th></tr></thead>
      <tbody data-cuerpo></tbody></table></div>
    <div class="card__foot"><span data-info></span><div class="pager" data-pager></div></div></div>`;

  const $ = (s) => host.querySelector(s);
  let peticion = 0;

  async function cargar() {
    const mia = ++peticion;
    try {
      const r = await api.incidentes.listar({ vista: st.vista, q: st.q, prioridad: st.prioridad, pagina: st.pagina, tamano });
      if (mia !== peticion) return;
      st.pagina = r.pagina;
      $('[data-total]').textContent = r.conteos.todos;
      $('[data-cuerpo]').innerHTML = r.contenido.length ? r.contenido.map(fila).join('')
        : '<tr><td colspan="5" class="empty">No hay incidentes que coincidan con tu búsqueda.</td></tr>';
      $('[data-info]').textContent = r.total
        ? `Mostrando ${(r.pagina - 1) * r.tamano + 1}–${Math.min(r.pagina * r.tamano, r.total)} de ${r.total} incidentes` : 'Sin resultados';
      $('[data-pager]').innerHTML = r.totalPaginas <= 1 ? '' :
        `<button data-p="${r.pagina - 1}" aria-label="Anterior" ${r.pagina === 1 ? 'disabled' : ''}>${icon('left')}</button>`
        + paginas(r.pagina, r.totalPaginas).map((n) => (n === '…' ? '<button disabled>…</button>'
          : `<button data-p="${n}" class="${n === r.pagina ? 'is-active' : ''}">${n}</button>`)).join('')
        + `<button data-p="${r.pagina + 1}" aria-label="Siguiente" ${r.pagina === r.totalPaginas ? 'disabled' : ''}>${icon('right')}</button>`;
    } catch (e) {
      if (mia === peticion) $('[data-cuerpo]').innerHTML = `<tr><td colspan="5" class="empty">${esc(e.message)}</td></tr>`;
    }
  }

  host.querySelectorAll('.tab').forEach((t) => t.addEventListener('click', () => {
    host.querySelectorAll('.tab').forEach((x) => x.classList.toggle('is-active', x === t));
    st.vista = t.dataset.vista; st.pagina = 1; cargar();
  }));
  $('[data-q]').addEventListener('input', debounce((e) => { st.q = e.target.value; st.pagina = 1; cargar(); }, 300));
  $('[data-filtros]').addEventListener('click', (e) => {
    const p = $('[data-panel]'); p.hidden = !p.hidden; e.currentTarget.setAttribute('aria-expanded', String(!p.hidden));
  });
  $('[data-prio]').addEventListener('change', (e) => { st.prioridad = e.target.value; st.pagina = 1; cargar(); });
  $('[data-limpiar]').addEventListener('click', () => {
    st.prioridad = ''; st.pagina = 1; $('[data-prio]').value = ''; cargar();
  });
  $('[data-pager]').addEventListener('click', (e) => {
    const b = e.target.closest('button[data-p]'); if (b && !b.disabled) { st.pagina = Number(b.dataset.p); cargar(); }
  });
  $('[data-cuerpo]').addEventListener('click', (e) => {
    const tr = e.target.closest('tr[data-id]'); if (tr && !e.target.closest('a')) location.hash = '#/incidentes/' + tr.dataset.id;
  });
  await cargar();
}

export default async function render({ el, query }){
  el.innerHTML = '<div class="page-head"><h1>Incidentes</h1></div><div data-tabla></div>';
  await montarTabla(el.querySelector('[data-tabla]'), { tamano: 10, titulo: 'Reportes recibidos', q: query.get('q') || '' });
}
