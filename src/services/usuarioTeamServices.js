import { apiFetch } from './api'

// Solo ADMIN. El backend crea siempre usuarios con rol TEAM.
export async function crearUsuarioTeam({ usuario, contrasena }) {
  return apiFetch('/api/team/usuarios', {
    method: 'POST',
    body: JSON.stringify({ usuario: usuario.trim(), contrasena }),
  })
}

export async function obtenerUsuariosTeam() {
  return apiFetch('/api/team/usuarios')
}
