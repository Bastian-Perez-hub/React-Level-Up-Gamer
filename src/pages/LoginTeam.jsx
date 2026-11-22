import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { loginTeam } from '../services/authServices'
import { haySesionTeam, iniciarSesionTeam } from '../utils/sesionTeam'

function LoginTeam() {
  const [datos, setDatos] = useState({
    usuario: '',
    contrasena: '',
  })
  const [mensaje, setMensaje] = useState('')
  const [cargando, setCargando] = useState(false)
  const navigate = useNavigate()

  // Si ya hay una sesión vigente, no tiene sentido volver a iniciar sesión.
  if (haySesionTeam()) {
    return <Navigate to="/admin/productos" replace />
  }

  function manejarCambio(evento) {
    setDatos({ ...datos, [evento.target.name]: evento.target.value })
  }

  async function manejarEnvio(evento) {
    evento.preventDefault()

    if (datos.usuario.trim() === '' || datos.contrasena.trim() === '') {
      setMensaje('Debe ingresar usuario y contraseña')
      return
    }

    setCargando(true)
    setMensaje('')

    try {
      const respuesta = await loginTeam(datos.usuario, datos.contrasena)
      iniciarSesionTeam({
        token: respuesta.token,
        usuario: respuesta.usuario,
        rol: respuesta.rol,
      })
      navigate('/admin/productos', { replace: true })
    } catch (error) {
      setMensaje(error.message)
    } finally {
      setCargando(false)
    }
  }

  return (
    <section className="login">
      <div className="register-card">
        <h2>Nuestro team</h2>
        <p className="register-subtitle">Acceso para el equipo Level-Up Gamer</p>

        <form onSubmit={manejarEnvio} noValidate>
          <div className="form-group">
            <label htmlFor="usuario">Usuario</label>
            <input
              type="text"
              id="usuario"
              name="usuario"
              value={datos.usuario}
              onChange={manejarCambio}
            />
          </div>

          <div className="form-group">
            <label htmlFor="contrasena">Contraseña</label>
            <input
              type="password"
              id="contrasena"
              name="contrasena"
              value={datos.contrasena}
              onChange={manejarCambio}
            />
          </div>

          <button type="submit" className="btn-registrar" disabled={cargando}>
            {cargando ? 'Ingresando...' : 'Ingresar'}
          </button>
          <p className="form-message">{mensaje}</p>
        </form>
      </div>
    </section>
  )
}

export default LoginTeam
