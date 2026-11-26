const CLAVE = 'levelup_cliente_sesion'

// A diferencia de la sesión del equipo, la del cliente va en localStorage:
// así permanece al cerrar la pestaña (y se comparte entre pestañas del mismo navegador).
export const EVENTO_SESION_CLIENTE_CAMBIADA = 'levelup:sesion-cliente-cambiada'

function notificarCambio() {
  window.dispatchEvent(new CustomEvent(EVENTO_SESION_CLIENTE_CAMBIADA))
}

function leerSesion() {
  try {
    const datos = localStorage.getItem(CLAVE)
    return datos ? JSON.parse(datos) : null
  } catch {
    limpiarSesion()
    return null
  }
}

function limpiarSesion() {
  localStorage.removeItem(CLAVE)
}

// Solo para la UX: la validación real la hace el backend al verificar el JWT.
function tokenVigente(token) {
  try {
    const parte = token.split('.')[1]
    if (!parte) return false

    const base64 = parte.replace(/-/g, '+').replace(/_/g, '/')
    const relleno = base64.length % 4 === 0 ? '' : '='.repeat(4 - (base64.length % 4))
    const payload = JSON.parse(atob(base64 + relleno))

    return typeof payload.exp === 'number' && payload.exp * 1000 > Date.now()
  } catch {
    return false
  }
}

export function iniciarSesionCliente({ token, clienteId, nombre, email } = {}) {
  localStorage.setItem(CLAVE, JSON.stringify({ token, clienteId, nombre, email }))
  notificarCambio()
}

export function cerrarSesionCliente() {
  limpiarSesion()
  notificarCambio()
}

export function obtenerTokenCliente() {
  const sesion = leerSesion()
  if (!sesion?.token || !tokenVigente(sesion.token)) {
    limpiarSesion()
    return null
  }
  return sesion.token
}

export function haySesionCliente() {
  return obtenerTokenCliente() !== null
}

export function obtenerDatosCliente() {
  if (!haySesionCliente()) return null
  const sesion = leerSesion()
  return {
    clienteId: sesion?.clienteId ?? null,
    nombre: sesion?.nombre ?? '',
    email: sesion?.email ?? '',
  }
}

// Otra pestaña cerró la sesión: avisamos para que el Header se actualice.
window.addEventListener('storage', (evento) => {
  if (evento.key === CLAVE) notificarCambio()
})
