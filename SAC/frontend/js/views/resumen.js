import { api } from '../api.js';
import { referencia, esc, relativo } from '../ui.js';
import { montarTabla } from './incidentes.js';

export default async function render({ el }){
  const r = await api.resumen();
  const actividad = r.actividad.map((a) => `<li><div><a href="#/incidentes/${a.incidenteId}">${referencia(a.incidenteId)}</a><span>${esc(a.mensaje)}</span><time>${esc(relativo(a.fecha))}</time></div></li>`).join('');
  el.innerHTML = `<div class="page-head"><h1>Resumen</h1></div>
    <div class="grid-metrics">${[['Abiertos', r.abiertos], ['Cerrados', r.cerrados], ['Pendientes de atención', r.pendientes], ['Total', r.total]].map(([label, value]) => `<div class="card metric"><div class="metric__label">${label}</div><div class="metric__value">${value}</div></div>`).join('')}</div>
    <div class="grid-dash"><div data-tabla></div><section class="card"><div class="card__head"><h2>Actividad reciente</h2></div><ul class="activity">${actividad || '<li>Sin actividad</li>'}</ul></section></div>`;
  await montarTabla(el.querySelector('[data-tabla]'), { verTodas: true });
}
