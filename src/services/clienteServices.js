import { apiFetch } from './api'

// Datos del formulario de registro de Registro.jsx.
export async function registrarCliente(datos) {
  return apiFetch('/api/clientes/registro', {
    method: 'POST',
    body: JSON.stringify({
      nombre: datos.nombre,
      apellido: datos.apellido,
      fechaNacimiento: datos.fechaNacimiento,
      email: datos.email,
      telefono: datos.telefono,
      contrasena: datos.contrasena,
    }),
  })
}

export async function loginCliente(email, contrasena) {
  return apiFetch('/api/clientes/login', {
    method: 'POST',
    body: JSON.stringify({ email, contrasena }),
  })
}
