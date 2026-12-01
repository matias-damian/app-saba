// Utilidades de interfaz: escape de HTML, iconos, fechas, badges, avisos, diálogos y saneado del contenido de guías.

export const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

const ICONOS = {
  grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  inbox: '<path d="M22 12h-6l-2 3h-4l-2-3H2"/><path d="M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"/>',
  book: '<path d="M2 4h6a4 4 0 0 1 4 4v13a3 3 0 0 0-3-3H2z"/><path d="M22 4h-6a4 4 0 0 0-4 4v13a3 3 0 0 1 3-3h7z"/>',
  users: '<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m21 21-4.3-4.3"/>',
  bell: '<path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9"/><path d="M10.3 21a1.94 1.94 0 0 0 3.4 0"/>',
  right: '<path d="m9 18 6-6-6-6"/>',
  left: '<path d="m15 18-6-6 6-6"/>',
  down: '<path d="m6 9 6 6 6-6"/>',
  back: '<path d="m12 19-7-7 7-7"/><path d="M19 12H5"/>',
  next: '<path d="M5 12h14"/><path d="m12 5 7 7-7 7"/>',
  check: '<path d="M20 6 9 17l-5-5"/>',
  plus: '<path d="M5 12h14"/><path d="M12 5v14"/>',
  filter: '<path d="M4 6h16"/><path d="M7 12h10"/><path d="M10 18h4"/>',
  download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><path d="m7 10 5 5 5-5"/><path d="M12 15V3"/>',
  edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4z"/>',
  x: '<path d="M18 6 6 18"/><path d="m6 6 12 12"/>',
  trash: '<path d="M3 6h18"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/><path d="m19 6-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 16v-4"/><path d="M12 8h.01"/>',
  help: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="3.5"/><path d="m5.6 5.6 3.9 3.9"/><path d="m14.5 14.5 3.9 3.9"/><path d="m14.5 9.5 3.9-3.9"/><path d="m5.6 18.4 3.9-3.9"/>',
  clip: '<path d="m21.4 11-9.2 9.2a5 5 0 0 1-7-7l9.2-9.2a3.3 3.3 0 0 1 4.7 4.7l-9.2 9.2a1.7 1.7 0 0 1-2.4-2.4l8.5-8.5"/>',
  external: '<path d="M7 17 17 7"/><path d="M7 7h10v10"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  timer: '<path d="M10 2h4"/><path d="m12 14 3-3"/><circle cx="12" cy="14" r="8"/>',
  menu: '<path d="M4 6h16"/><path d="M4 12h16"/><path d="M4 18h16"/>',
  more: '<circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/>',
  link: '<path d="M10 13a5 5 0 0 0 7.5.5l3-3a5 5 0 0 0-7-7l-1.7 1.7"/><path d="M14 11a5 5 0 0 0-7.5-.5l-3 3a5 5 0 0 0 7 7l1.7-1.7"/>',
  olist: '<path d="M10 6h11"/><path d="M10 12h11"/><path d="M10 18h11"/><path d="M4 6h1v4"/><path d="M4 10h2"/><path d="M6 18H4c0-1 2-2 2-3s-1-1.5-2-1"/>',
  logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="m16 17 5-5-5-5"/><path d="M21 12H9"/>',
  phone: '<path d="M22 16.9v3a2 2 0 0 1-2.2 2 19.8 19.8 0 0 1-8.6-3.1 19.5 19.5 0 0 1-6-6A19.8 19.8 0 0 1 2.1 4.2 2 2 0 0 1 4.1 2h3a2 2 0 0 1 2 1.7c.1 1 .4 1.9.7 2.8a2 2 0 0 1-.5 2.1L8.1 9.9a16 16 0 0 0 6 6l1.3-1.3a2 2 0 0 1 2.1-.4c.9.3 1.8.6 2.8.7a2 2 0 0 1 1.7 2z"/>',
};
export const icon = (n, extra = '') => `<svg class="icon ${extra}" viewBox="0 0 24 24" aria-hidden="true">${ICONOS[n] || ''}</svg>`;

export const ETIQUETA_ESTADO = { ABIERTO: 'Abierto', CERRADO: 'Cerrado' };
export const ETIQUETA_PRIORIDAD = { ALTA: 'Alta', MEDIA: 'Media', BAJA: 'Baja' };
export const badgeEstado = (e) => `<span class="badge badge--${esc(e.toLowerCase())}">${esc(ETIQUETA_ESTADO[e] || e)}</span>`;
export const prioridad = (p) => `<span class="prio prio--${esc(p.toLowerCase())}">${esc(ETIQUETA_PRIORIDAD[p] || p)}</span>`;
export const iniciales = (n) => (n || '?').split(/\s+/).slice(0, 2).map((p) => p[0]).join('').toUpperCase();

// ---- fechas (el backend envía LocalDateTime sin zona: el navegador lo interpreta como hora local)
const f = (iso) => new Date(iso);
export function relativo(iso) {
  if (!iso) return '—';
  const min = Math.floor((Date.now() - f(iso)) / 60000);
  if (min < 1) return 'Ahora mismo';
  if (min < 60) return `Hace ${min} min`;
  const h = Math.floor(min / 60);
  if (h < 24) return `Hace ${h} h`;
  const d = Math.floor(h / 24);
  return d === 1 ? 'Ayer' : `Hace ${d} d`;
}
export const fechaHora = (iso) => f(iso).toLocaleString('es', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
export const fechaCorta = (iso) => f(iso).toLocaleDateString('es', { day: 'numeric', month: 'short', year: 'numeric' });
export const hora = (iso) => f(iso).toLocaleTimeString('es', { hour: '2-digit', minute: '2-digit' });
export function fechaTimeline(iso) {
  const d = f(iso), hoy = new Date();
  if (d.toDateString() === hoy.toDateString()) return 'Hoy, ' + hora(iso);
  return relativo(iso).startsWith('Hace') && Date.now() - d < 36e5 * 24 * 2 ? relativo(iso) : fechaCorta(iso) + ', ' + hora(iso);
}
export function fechaGuia(iso) {
  const d = f(iso), hoy = new Date();
  if (d.toDateString() === hoy.toDateString()) return 'Hoy, ' + hora(iso);
  const dias = Math.floor((hoy - d) / 864e5);
  return dias <= 1 ? 'Ayer' : dias < 14 ? `Hace ${dias} días` : fechaCorta(iso);
}
export function duracion(min) {
  if (min == null) return '—';
  const h = Math.floor(min / 60), m = min % 60;
  return h ? `${h} h ${String(m).padStart(2, '0')} m` : `${m} m`;
}

export const debounce = (fn, ms = 250) => { let t; return (...a) => { clearTimeout(t); t = setTimeout(() => fn(...a), ms); }; };

// ---- avisos y diálogos
export function toast(mensaje, tipo = '') {
  let host = document.querySelector('.toasts');
  if (!host) { host = document.createElement('div'); host.className = 'toasts'; host.setAttribute('role', 'status'); document.body.appendChild(host); }
  const t = document.createElement('div');
  t.className = 'toast ' + (tipo ? 'toast--' + tipo : '');
  t.textContent = mensaje;
  host.appendChild(t);
  setTimeout(() => t.remove(), 4200);
}

/** Diálogo de confirmación. Con opciones.campo muestra una caja de texto y resuelve con su valor; si cancelan resuelve null. */
export function confirmar({ titulo, texto, aceptar = 'Aceptar', peligro = false, campo = null }) {
  return new Promise((resolve) => {
    const back = document.createElement('div');
    back.className = 'modal-back';
    back.innerHTML = `<div class="modal" role="dialog" aria-modal="true" aria-label="${esc(titulo)}">
      <h3>${esc(titulo)}</h3><p>${esc(texto)}</p>
      ${campo ? `<div class="field"><label for="m-campo">${esc(campo)}</label><textarea id="m-campo" class="textarea" maxlength="4000"></textarea></div>` : ''}
      <div class="modal__actions"><button class="btn" data-no>Cancelar</button>
      <button class="btn ${peligro ? '' : 'btn--primary'}" data-si ${peligro ? 'style="background:#dc2626;border-color:#dc2626;color:#fff"' : ''}>${esc(aceptar)}</button></div></div>`;
    document.body.appendChild(back);
    const cerrar = (v) => { back.remove(); document.removeEventListener('keydown', tecla); resolve(v); };
    const tecla = (e) => { if (e.key === 'Escape') cerrar(null); };
    document.addEventListener('keydown', tecla);
    back.addEventListener('click', (e) => { if (e.target === back) cerrar(null); });
    back.querySelector('[data-no]').onclick = () => cerrar(null);
    back.querySelector('[data-si]').onclick = () => cerrar(campo ? back.querySelector('#m-campo').value : true);
    (back.querySelector('#m-campo') || back.querySelector('[data-si]')).focus();
  });
}

// ---- saneado del HTML de las guías (lista blanca de etiquetas; sin atributos salvo href http/https)
const PERMITIDAS = new Set(['H2', 'H3', 'P', 'OL', 'UL', 'LI', 'STRONG', 'B', 'EM', 'I', 'U', 'BR', 'A', 'SPAN', 'DIV']);
const PELIGROSAS = new Set(['SCRIPT', 'STYLE', 'IFRAME', 'OBJECT', 'EMBED', 'LINK', 'META', 'FORM', 'TEMPLATE']);
function limpiar(nodo) {
  [...nodo.childNodes].forEach((h) => {
    if (h.nodeType === 3) return;
    if (h.nodeType !== 1) { h.remove(); return; }
    const tag = h.tagName.toUpperCase();
    if (PELIGROSAS.has(tag)) { h.remove(); return; }
    limpiar(h);
    if (!PERMITIDAS.has(tag)) { h.replaceWith(...h.childNodes); return; }
    [...h.attributes].forEach((a) => { if (!(tag === 'A' && a.name === 'href')) h.removeAttribute(a.name); });
    if (tag === 'A') {
      if (/^https?:\/\//i.test(h.getAttribute('href') || '')) { h.setAttribute('target', '_blank'); h.setAttribute('rel', 'noopener noreferrer'); }
      else h.removeAttribute('href');
    }
  });
}
export function sanear(html) {
  const doc = new DOMParser().parseFromString('<body>' + (html || '') + '</body>', 'text/html');
  limpiar(doc.body);
  return doc.body.innerHTML;
}

export const referencia = (id) => `INC-${id}`;
