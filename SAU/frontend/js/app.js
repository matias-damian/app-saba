import { api } from './api.js';
import { referencia, esc, icon, relativo, debounce, toast } from './ui.js';

const RUTAS = [
  { re: /^\/resumen$/, vista: './views/resumen.js', seccion: 'resumen', crumb: ['Resumen'] },
  { re: /^\/incidentes$/, vista: './views/incidentes.js', seccion: 'incidentes', crumb: ['Incidentes'] },
  { re: /^\/incidentes\/(\d+)$/, vista: './views/incidente-detalle.js', seccion: 'incidentes', crumb: ['Incidentes'] },
  { re: /^\/guias(?:\/(\d+))?$/, vista: './views/guias.js', seccion: 'guias', crumb: ['Guías'] },
  { re: /^\/contactos$/, vista: './views/contactos.js', seccion: 'contactos', crumb: ['Contactos'] },
];
const NAV = [
  ['resumen', 'Resumen', 'grid'], ['incidentes', 'Incidentes', 'inbox'], ['guias', 'Guías', 'book'], ['contactos', 'Contactos', 'users'],
];
let navId = 0;
let ultimoResumen = null;

function construirShell() {
  document.getElementById('app').innerHTML = `
  <aside class="sidebar" id="sidebar">
    <a class="brand" href="#/resumen" aria-label="Servicio de atención al cliente"><img class="brand__img" src="img/saba-logo.png" alt="Saba"></a>
    <div class="brand__sub">Servicio de atención al cliente</div>
    
    <nav class="nav" aria-label="Principal">
      ${NAV.map(([k, t, i]) => `<a class="nav__link" data-nav="${k}" href="#/${k}">${icon(i)}<span>${t}</span>${k === 'incidentes' ? '<span class="nav__badge" id="badge-inc" hidden></span>' : ''}</a>`).join('')}
    </nav>
    <div class="sidebar__spacer"></div>
  </aside>
  <div class="backdrop" id="backdrop"></div>
  <div class="main">
    <header class="topbar">
      <button class="btn btn--icon topbar__menu" id="btn-menu" aria-label="Abrir menú">${icon('menu')}</button>
      <nav class="crumbs" id="crumbs" aria-label="Ruta"></nav>
      <div class="topbar__spacer"></div>
      <div class="search-global menu-host">
        ${icon('search')}<input id="q-global" type="search" placeholder="Buscar" autocomplete="off" aria-label="Buscar"><span class="kbd">⌘ K</span>
        <div class="menu" id="menu-busqueda" style="left:0;right:auto;width:100%;max-width:none" hidden></div>
      </div>
      <div class="menu-host">
        <button class="btn btn--icon" id="btn-notif" aria-label="Notificaciones">${icon('bell')}<span class="notif-dot" id="notif-dot" hidden></span></button>
        <div class="menu" id="menu-notif" style="width:320px" hidden></div>
      </div>
      <button class="btn btn--icon" id="btn-salir" aria-label="Cerrar sesión">${icon('logout')}</button>
    </header>
    <main class="content" id="vista"></main>
    
  </div>`;

  const sidebar = document.getElementById('sidebar'), back = document.getElementById('backdrop');
  const alternarMenu = (abrir) => { sidebar.classList.toggle('is-open', abrir); back.classList.toggle('is-open', abrir); };
  document.getElementById('btn-menu').onclick = () => alternarMenu(!sidebar.classList.contains('is-open'));
  back.onclick = () => alternarMenu(false);
  window.addEventListener('hashchange', () => alternarMenu(false));

  document.getElementById('btn-salir').onclick = async () => { await api.logout(); location.href = 'login.html'; };
  document.getElementById('btn-notif').onclick = abrirNotificaciones;
  document.addEventListener('click', (e) => {
    document.querySelectorAll('.menu-host > .menu').forEach((m) => { if (!m.parentElement.contains(e.target)) m.hidden = true; });
  });
  prepararBusqueda();
}

function alternar(id) {
  const m = document.getElementById(id);
  const abrir = m.hidden;
  document.querySelectorAll('.menu-host > .menu').forEach((x) => { x.hidden = true; });
  m.hidden = !abrir;
}

async function abrirNotificaciones() {
  const m = document.getElementById('menu-notif');
  alternar('menu-notif');
  if (m.hidden) return;
  m.innerHTML = '<div class="menu__empty">Cargando…</div>';
  try {
    const r = await refrescarResumen();
    const items = r.actividad.map((a) => `<a class="menu__item" href="#/incidentes/${a.incidenteId}"><span><strong>${referencia(a.incidenteId)}</strong><small>${esc(a.mensaje)} · ${esc(relativo(a.fecha))}</small></span></a>`).join('');
    m.innerHTML = `<div class="menu__title">Pendientes de atención</div><div class="menu__empty">${r.pendientes}</div>
      <div class="menu__title">Actividad reciente</div>${items || '<div class="menu__empty">Sin actividad</div>'}`;
  } catch (e) { m.innerHTML = `<div class="menu__empty">${esc(e.message)}</div>`; }
}

function prepararBusqueda() {
  const input = document.getElementById('q-global'), menu = document.getElementById('menu-busqueda');
  const buscar = debounce(async () => {
    const q = input.value.trim();
    if (q.length < 2) { menu.hidden = true; return; }
    try {
      const [inc, gui] = await Promise.all([api.incidentes.listar({ q, tamano: 4 }), api.guias.listar({ q })]);
      const a = inc.contenido.map((i) => `<a class="menu__item" href="#/incidentes/${i.id}"><span><strong>${referencia(i.id)}</strong> ${esc(i.falla)}</span></a>`).join('');
      const b = gui.slice(0, 4).map((g) => `<a class="menu__item" href="#/guias/${g.id}"><span>${esc(g.titulo)}</span></a>`).join('');
      menu.innerHTML = (a ? `<div class="menu__title">Incidentes</div>${a}` : '') + (b ? `<div class="menu__title">Guías</div>${b}` : '')
        || '<div class="menu__empty">Sin resultados</div>';
      menu.hidden = false;
    } catch (e) { menu.innerHTML = `<div class="menu__empty">${esc(e.message)}</div>`; menu.hidden = false; }
  }, 280);
  input.addEventListener('input', buscar);
  input.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && input.value.trim()) { location.hash = '#/incidentes?q=' + encodeURIComponent(input.value.trim()); menu.hidden = true; }
    if (e.key === 'Escape') { menu.hidden = true; input.blur(); }
  });
  menu.addEventListener('click', () => { menu.hidden = true; input.value = ''; });
  document.addEventListener('keydown', (e) => {
    if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); input.focus(); input.select(); }
  });
}

async function refrescarResumen() {
  ultimoResumen = await api.resumen();
  const b = document.getElementById('badge-inc');
  if (b) { b.textContent = ultimoResumen.abiertos; b.hidden = false; }
  const dot = document.getElementById('notif-dot');
  if (dot) dot.hidden = !ultimoResumen.pendientes;
  return ultimoResumen;
}

function pintarCrumbs(items) {
  const partes = items.map((t, i) => (i === items.length - 1 ? `<strong>${esc(t)}</strong>` : `<span>${esc(t)}</span>`));
  document.getElementById('crumbs').innerHTML = partes.join(icon('right'));
}

async function enrutar() {
  const id = ++navId;
  const [ruta, qs] = (location.hash.slice(1) || '/resumen').split('?');
  const r = RUTAS.find((x) => x.re.test(ruta));
  if (!r) { location.hash = '#/resumen'; return; }
  const params = ruta.match(r.re).slice(1);
  document.querySelectorAll('[data-nav]').forEach((a) => a.classList.toggle('is-active', a.dataset.nav === r.seccion));
  pintarCrumbs(r.crumb);

  const cont = document.getElementById('vista');
  const el = document.createElement('div');
  el.innerHTML = '<div class="loading">Cargando…</div>';
  cont.replaceChildren(el);
  window.scrollTo(0, 0);
  try {
    const modulo = await import(r.vista);
    if (id !== navId) return;
    el.innerHTML = '';
    await modulo.default({ el, params, query: new URLSearchParams(qs || ''), setCrumb: pintarCrumbs });
  } catch (e) {
    if (id !== navId) return;
    el.innerHTML = `<div class="card"><div class="empty">${esc(e.message || 'No se pudo cargar la vista')}</div></div>`;
  }
  refrescarResumen().catch(() => {});
}

(async function iniciar() {
  try {
    const r = await api.me();
    if (!r.autenticado){ location.replace('login.html'); return; }
    construirShell();
  } catch { location.replace('login.html'); return; }
  window.addEventListener('hashchange', enrutar);
  window.addEventListener('sau:cambio', () => refrescarResumen().catch(() => {}));
  enrutar();
})();

export { toast };
