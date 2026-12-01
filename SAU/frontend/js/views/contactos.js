import { api } from '../api.js';
import { debounce, esc, icon, toast } from '../ui.js';

export default async function render({ el }){
  let contactos = [], editando = null;
  el.innerHTML = `<div class="page-head"><h1>Contactos</h1><button class="btn btn--primary" data-nuevo>${icon('plus')} Nuevo contacto</button></div>
    <section class="card"><div class="toolbar"><div class="input-wrap">${icon('search')}<input class="input input--search" type="search" placeholder="Buscar" aria-label="Buscar contactos" data-q></div></div>
    <div class="table-wrap"><table class="tabla"><thead><tr><th>Nombre</th><th>Teléfono</th><th></th></tr></thead><tbody data-cuerpo></tbody></table></div></section>`;
  const $ = (s) => el.querySelector(s);

  function pintar(){
    const lista = editando === 0 ? [{ id: 0, nombre: '', telefono: '' }, ...contactos] : contactos;
    $('[data-cuerpo]').innerHTML = lista.map((c) => editando === c.id
      ? `<tr data-id="${c.id}"><td><input class="input" data-nombre aria-label="Nombre" maxlength="80" value="${esc(c.nombre)}"></td><td><input class="input" data-telefono type="tel" aria-label="Teléfono" maxlength="20" value="${esc(c.telefono)}"></td><td><div class="actions-cell"><button class="btn" data-guardar>Guardar</button><button class="btn" data-cancelar>Cancelar</button></div></td></tr>`
      : `<tr data-id="${c.id}"><td>${esc(c.nombre)}</td><td>${esc(c.telefono)}</td><td><button class="btn" data-editar>Editar</button></td></tr>`).join('') || '<tr><td colspan="3" class="empty">No hay contactos registrados</td></tr>';
    $('[data-nombre]')?.focus();
  }

  async function cargar(){
    contactos = await api.contactos.listar({ q: $('[data-q]').value.trim() });
    pintar();
  }

  async function guardar(tr){
    const datos = { nombre: tr.querySelector('[data-nombre]').value.trim(), telefono: tr.querySelector('[data-telefono]').value.trim() };
    const boton = tr.querySelector('[data-guardar]');
    boton.disabled = true;
    try{
      if (editando === 0) await api.contactos.crear(datos);
      else await api.contactos.actualizar(editando, datos);
      editando = null;
      await cargar();
      toast('Contacto guardado', 'ok');
    }catch(e){ toast(e.message, 'error'); boton.disabled = false; }
  }

  $('[data-nuevo]').onclick = () => { editando = 0; pintar(); };
  $('[data-q]').oninput = debounce(() => { editando = null; cargar().catch((e) => toast(e.message, 'error')); }, 280);
  $('[data-cuerpo]').onclick = (e) => {
    const tr = e.target.closest('tr[data-id]');
    if (!tr) return;
    if (e.target.closest('[data-editar]')){ editando = Number(tr.dataset.id); pintar(); }
    if (e.target.closest('[data-cancelar]')){ editando = null; pintar(); }
    if (e.target.closest('[data-guardar]')) guardar(tr);
  };
  $('[data-cuerpo]').onkeydown = (e) => {
    if (editando === null) return;
    if (e.key === 'Enter'){ e.preventDefault(); guardar(e.target.closest('tr')); }
    if (e.key === 'Escape'){ editando = null; pintar(); }
  };
  await cargar();
}
