const CLAVE = 'levelup_team_sesion'

// La sesión guarda token, usuario y rol en sessionStorage (nunca en localStorage).
function leerSesion() {
  try {
    const datos = sessionStorage.getItem(CLAVE)
    return datos ? JSON.parse(datos) : null
  } catch {
    cerrarSesionTeam()
    return null
  }
}

// Solo para la UX: decodifica el claim "exp" del JWT. La validación real la hace el backend.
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

export function iniciarSesionTeam({ token, usuario, rol } = {}) {
  sessionStorage.setItem(CLAVE, JSON.stringify({ token, usuario, rol }))
}

export function cerrarSesionTeam() {
  sessionStorage.removeItem(CLAVE)
}

export function obtenerToken() {
  const sesion = leerSesion()
  if (!sesion?.token || !tokenVigente(sesion.token)) {
    cerrarSesionTeam()
    return null
  }
  return sesion.token
}

export function haySesionTeam() {
  return obtenerToken() !== null
}

export function obtenerUsuarioTeam() {
  return haySesionTeam() ? leerSesion()?.usuario ?? null : null
}

export function obtenerRolTeam() {
  return haySesionTeam() ? leerSesion()?.rol ?? null : null
}

export function esAdminTeam() {
  return haySesionTeam() && obtenerRolTeam() === 'ADMIN'
}
