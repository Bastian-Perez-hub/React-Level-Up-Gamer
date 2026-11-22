import { cerrarSesionTeam, obtenerToken } from '../utils/sesionTeam'

const BASE_URL = import.meta.env.VITE_API_URL ?? ''

// Evento para que el router redirija a /team sin recargar la página completa.
export const EVENTO_SESION_EXPIRADA = 'levelup:sesion-expirada'

async function parsearCuerpo(respuesta) {
  const texto = await respuesta.text()
  if (!texto) return null
  try {
    return JSON.parse(texto)
  } catch {
    return texto
  }
}

export async function apiFetch(ruta, opciones = {}) {
  const token = obtenerToken()
  const { headers: headersOpciones = {}, ...resto } = opciones

  // Se fusionan los headers: opciones.headers ya no reemplaza a los predeterminados.
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...headersOpciones,
  }

  const respuesta = await fetch(`${BASE_URL}${ruta}`, {
    ...resto,
    headers,
  })

  if (respuesta.status === 204) {
    return null
  }

  const datos = await parsearCuerpo(respuesta)

  if (!respuesta.ok) {
    const mensaje =
      datos && typeof datos === 'object' && 'mensaje' in datos
        ? datos.mensaje
        : `Error ${respuesta.status}`

    // Un 401 en el login significa credenciales incorrectas: no cerramos sesión ni redirigimos.
    if (respuesta.status === 401 && ruta !== '/api/auth/login') {
      cerrarSesionTeam()
      window.dispatchEvent(new CustomEvent(EVENTO_SESION_EXPIRADA))
    }

    throw new Error(mensaje)
  }

  return datos
}
