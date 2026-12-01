import { api } from '../api.js';
import { badgeEstado, referencia, esc, fechaHora, icon, prioridad, toast } from '../ui.js';

export default async function render({ el, params, setCrumb }){
  let inc = await api.incidentes.obtener(params[0]);
  setCrumb(['Incidentes', String(inc.id)]);

  function pintar(){
    const cerrado = inc.estado === 'CERRADO';
    el.innerHTML = `<a class="back-link" href="#/incidentes">${icon('back')} Volver a incidentes</a>
      <div class="case-head"><div><div class="case-code">${referencia(inc.id)} ${badgeEstado(inc.estado)}</div><h1>${esc(inc.falla)}</h1><div class="meta">${esc(inc.parkingNombre)} · ${esc(inc.equipo)}</div></div></div>
      <div class="case-grid"><div class="stack">
        <section class="card"><div class="card__head"><h2>Reporte del operador</h2></div><div class="card__body"><p class="report-text">${esc(inc.observaciones)}</p>
          <div class="evidence">${inc.evidencias.map((ruta, index) => `<a href="${esc(ruta)}" target="_blank" rel="noopener"><img src="${esc(ruta)}" alt="Evidencia ${index + 1}" loading="lazy"><span>Foto ${index + 1}</span></a>`).join('')}</div></div></section>
        <section class="card"><div class="card__head"><h2>Seguimientos de SAU</h2></div><div class="card__body">
          ${inc.seguimientos.filter((s) => s.tipo === 'SEGUIMIENTO').map((s) => `<article class="followup"><time>${esc(fechaHora(s.fecha))}</time><p>${esc(s.mensaje)}</p></article>`).join('') || '<p class="hint">Sin seguimientos registrados</p>'}
          ${cerrado ? '' : `<form data-seguimiento><div class="field"><label for="seguimiento">Nuevo seguimiento</label><textarea id="seguimiento" class="textarea" maxlength="4000" required></textarea></div><div class="form-actions"><button class="btn btn--primary" type="submit">Agregar seguimiento</button></div></form>`}
        </div></section></div>
        <aside class="stack"><section class="card"><div class="card__head"><h2>Información del incidente</h2></div><dl class="info-list">
          <div class="info-row"><dt>Prioridad</dt><dd>${prioridad(inc.prioridad)}</dd></div>
          <div class="info-row"><dt>Operador</dt><dd>${esc(inc.autorNombre)}</dd></div>
          <div class="info-row"><dt>Correo</dt><dd>${esc(inc.autorCorreo)}</dd></div>
          <div class="info-row"><dt>Registrado</dt><dd>${esc(fechaHora(inc.fechaCreacion))}</dd></div>
          </dl></section>
          <section class="card"><div class="card__head"><h2>Resultado</h2></div><div class="card__body">${cerrado
            ? `<p class="report-text">${esc(inc.resultado)}</p><p class="hint">Cerrado el ${esc(fechaHora(inc.fechaResolucion))}</p>`
            : '<form data-cierre><div class="field"><label for="resultado">Resultado de la atención</label><textarea id="resultado" class="textarea" maxlength="4000" required></textarea></div><div class="form-actions"><button class="btn btn--primary" type="submit">Cerrar incidente</button></div></form>'}
          </div></section></aside></div>`;
    el.querySelector('[data-seguimiento]')?.addEventListener('submit', guardar);
    el.querySelector('[data-cierre]')?.addEventListener('submit', guardar);
  }

  async function guardar(e){
    e.preventDefault();
    const form = e.currentTarget;
    const texto = form.querySelector('textarea');
    if (!texto.value.trim()){ texto.setCustomValidity('Escribe el contenido'); texto.reportValidity(); return; }
    texto.setCustomValidity('');
    const boton = form.querySelector('button');
    boton.disabled = true;
    try{
      inc = form.hasAttribute('data-cierre') ? await api.incidentes.cerrar(inc.id, texto.value.trim()) : await api.incidentes.seguimiento(inc.id, texto.value.trim());
      pintar();
      toast(inc.estado === 'CERRADO' ? 'Incidente cerrado' : 'Seguimiento agregado', 'ok');
      window.dispatchEvent(new Event('sau:cambio'));
    }catch(error){ toast(error.message, 'error'); boton.disabled = false; }
  }

  pintar();
}
