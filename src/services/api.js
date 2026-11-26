import { cerrarSesionTeam, obtenerToken } from '../utils/sesionTeam'
import { cerrarSesionCliente, obtenerTokenCliente } from '../utils/sesionCliente'

const BASE_URL = import.meta.env.VITE_API_URL ?? ''

// Eventos para que el router redirija sin recargar la página completa.
export const EVENTO_SESION_EXPIRADA = 'levelup:sesion-expirada'
export const EVENTO_SESION_CLIENTE_EXPIRADA = 'levelup:sesion-cliente-expirada'

function esRutaDeCliente(ruta, metodo) {
  return (
    ruta === '/api/compras/mias' ||
    (ruta === '/api/compras' && metodo.toUpperCase() === 'POST')
  )
}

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
  const metodo = opciones.method ?? 'GET'
  const esCliente = esRutaDeCliente(ruta, metodo)
  // Compras/historial usan el token del cliente; el panel del equipo usa el suyo.
  const token = esCliente ? obtenerTokenCliente() : obtenerToken()
  const { headers: headersOpciones = {}, ...resto } = opciones

  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...headersOpciones,
  }

  const respuesta = await fetch(`${BASE_URL}${ruta}`, {
    ...resto,
    method: metodo,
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

    // En los login, un 401 son credenciales incorrectas: no cerramos sesión.
    const esLogin = ruta === '/api/auth/login' || ruta === '/api/clientes/login'

    if (respuesta.status === 401 && !esLogin) {
      if (esCliente) {
        cerrarSesionCliente()
        window.dispatchEvent(new CustomEvent(EVENTO_SESION_CLIENTE_EXPIRADA))
      } else {
        cerrarSesionTeam()
        window.dispatchEvent(new CustomEvent(EVENTO_SESION_EXPIRADA))
      }
    }

    throw new Error(mensaje)
  }

  return datos
}
