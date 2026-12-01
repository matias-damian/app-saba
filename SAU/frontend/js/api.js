const BASE = (window.SAU_API_BASE || '').replace(/\/$/, '');

async function pedir(metodo, ruta, cuerpo){
  let res;
  try{
    res = await fetch(BASE + '/api' + ruta, {
      method: metodo,
      headers: cuerpo === undefined ? {} : { 'Content-Type': 'application/json' },
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
    });
  }catch{
    throw new Error('No se pudo conectar con el servidor');
  }
  if (res.status === 401 && ruta !== '/auth/login'){
    location.href = 'login.html';
    throw new Error('Ingresa la contraseña para continuar');
  }
  if (res.status === 204 || res.headers.get('Content-Length') === '0') return null;
  const texto = await res.text();
  const datos = texto && res.headers.get('Content-Type')?.includes('json') ? JSON.parse(texto) : texto;
  if (!res.ok) throw new Error(datos?.mensaje || 'No se pudo completar la operación');
  return datos;
}

function qs(params){
  const valores = new URLSearchParams();
  Object.entries(params || {}).forEach(([k, v]) => { if (v !== undefined && v !== null && v !== '') valores.set(k, v); });
  return valores.size ? '?' + valores : '';
}

export const api = {
  login: (password) => pedir('POST', '/auth/login', { password }),
  logout: () => pedir('POST', '/auth/logout'),
  me: () => pedir('GET', '/auth/me'),
  catalogos: () => pedir('GET', '/catalogos'),
  resumen: () => pedir('GET', '/resumen'),
  incidentes: {
    listar: (p) => pedir('GET', '/incidentes' + qs(p)),
    obtener: (id) => pedir('GET', '/incidentes/' + id),
    seguimiento: (id, mensaje) => pedir('POST', '/incidentes/' + id + '/seguimientos', { mensaje }),
    cerrar: (id, resolucion) => pedir('POST', '/incidentes/' + id + '/cerrar', { resolucion }),
  },
  guias: {
    listar: (p) => pedir('GET', '/guias' + qs(p)),
    crear: (d) => pedir('POST', '/guias', d),
    actualizar: (id, d) => pedir('PUT', '/guias/' + id, d),
    eliminar: (id) => pedir('DELETE', '/guias/' + id),
  },
  contactos: {
    listar: (p) => pedir('GET', '/contactos' + qs(p)),
    crear: (d) => pedir('POST', '/contactos', d),
    actualizar: (id, d) => pedir('PUT', '/contactos/' + id, d),
  },
};
