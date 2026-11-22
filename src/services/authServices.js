import { apiFetch } from './api'

// Login del equipo. El backend normaliza el usuario y valida la contraseña.
export async function loginTeam(usuario, contrasena) {
  return apiFetch('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ usuario: usuario.trim(), contrasena }),
  })
}
