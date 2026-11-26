import { apiFetch } from './api'

// items = [{ codigo, cantidad }], clienteId viene de la sesión del cliente.
export async function crearCompra(items, clienteId) {
  const detalles = items.map(({ codigo, cantidad }) => ({
    codigo,
    cantidad: Number(cantidad),
  }))

  return apiFetch('/api/compras', {
    method: 'POST',
    body: JSON.stringify({ clienteId, items: detalles }),
  })
}

// Lista todas las compras (más recientes primero). Solo para el panel del equipo.
export async function obtenerCompras() {
  return apiFetch('/api/compras')
}

// Historial del cliente en sesión: el backend filtra por el id del JWT.
export async function obtenerMisCompras() {
  return apiFetch('/api/compras/mias')
}
