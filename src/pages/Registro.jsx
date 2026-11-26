import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { hayCamposVacios, correoValido, telefonoValido, esCorreoDuoc } from '../utils/validaciones'
import { registrarCliente, loginCliente } from '../services/clienteServices'
import { iniciarSesionCliente } from '../utils/sesionCliente'

const registroVacio = {
  nombre: '',
  apellido: '',
  fechaNacimiento: '',
  email: '',
  telefono: '',
  contrasena: '',
  confirmar: '',
}

const loginVacio = { email: '', contrasena: '' }

function Registro() {
  const ubicacion = useLocation()
  const navegar = useNavigate()
  // La ruta puede abrir directamente el login (desde el header o el carrito).
  // modoManual permite cambiar de pestaña sin volver a navegar.
  const [modoManual, setModoManual] = useState(null)
  const modo = modoManual ?? (ubicacion.state?.modo === 'login' ? 'login' : 'registro')
  const [registro, setRegistro] = useState(registroVacio)
  const [login, setLogin] = useState(loginVacio)
  const [mensaje, setMensaje] = useState('')
  const [esError, setEsError] = useState(false)
  const [cargando, setCargando] = useState(false)

  const destino = ubicacion.state?.desde ?? '/'

  function cambiarModo(nuevoModo) {
    setModoManual(nuevoModo)
    setMensaje('')
    setEsError(false)
  }

  function manejarCambioRegistro(evento) {
    setRegistro({ ...registro, [evento.target.name]: evento.target.value })
  }

  function manejarCambioLogin(evento) {
    setLogin({ ...login, [evento.target.name]: evento.target.value })
  }

  function iniciarSesion(respuesta) {
    iniciarSesionCliente({
      token: respuesta.token,
      clienteId: respuesta.clienteId,
      nombre: respuesta.nombre,
      email: respuesta.email,
    })
    navegar(destino, { replace: true })
  }

  async function manejarRegistro(evento) {
    evento.preventDefault()

    if (hayCamposVacios(registro)) {
      setMensaje('Debe rellenar todas las casillas')
      setEsError(true)
      return
    }
    if (!correoValido(registro.email) || !telefonoValido(registro.telefono)) {
      setMensaje('El correo o el teléfono no tienen el formato correcto')
      setEsError(true)
      return
    }
    if (registro.contrasena.length < 6) {
      setMensaje('La contraseña debe tener al menos 6 caracteres')
      setEsError(true)
      return
    }
    if (registro.contrasena !== registro.confirmar) {
      setMensaje('Las contraseñas no coinciden')
      setEsError(true)
      return
    }

    setCargando(true)
    setMensaje('')
    try {
      await registrarCliente(registro)
      const respuesta = await loginCliente(registro.email, registro.contrasena)
      const detalle = esCorreoDuoc(registro.email)
        ? ' ¡Felicidades! Tienes un descuento especial por ser parte de Duoc UC.'
        : ' ¡Bienvenido a Level-Up Gamer!'
      iniciarSesion(respuesta)
      setMensaje(`Registro exitoso.${detalle}`)
    } catch (error) {
      setMensaje(error.message)
      setEsError(true)
    } finally {
      setCargando(false)
    }
  }

  async function manejarLogin(evento) {
    evento.preventDefault()

    if (login.email.trim() === '' || login.contrasena.trim() === '') {
      setMensaje('Debe ingresar correo y contraseña')
      setEsError(true)
      return
    }

    setCargando(true)
    setMensaje('')
    try {
      const respuesta = await loginCliente(login.email.trim(), login.contrasena)
      iniciarSesion(respuesta)
    } catch (error) {
      setMensaje(error.message)
      setEsError(true)
    } finally {
      setCargando(false)
    }
  }

  return (
    <section className="login">
      <div className="register-card">
        <h2>{modo === 'login' ? 'Iniciar sesión' : 'Crear cuenta'}</h2>
        <p className="register-subtitle">
          {modo === 'login'
            ? 'Ingresa para comprar y ver tus compras'
            : 'Únete a Level-Up Gamer'}
        </p>

        <div className="auth-tabs">
          <button
            type="button"
            className={`auth-tab ${modo === 'registro' ? 'active' : ''}`}
            onClick={() => cambiarModo('registro')}
          >
            Crear cuenta
          </button>
          <button
            type="button"
            className={`auth-tab ${modo === 'login' ? 'active' : ''}`}
            onClick={() => cambiarModo('login')}
          >
            Iniciar sesión
          </button>
        </div>

        {modo === 'registro' ? (
          <form onSubmit={manejarRegistro} noValidate>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="nombre">Nombre</label>
                <input
                  type="text"
                  id="nombre"
                  name="nombre"
                  value={registro.nombre}
                  onChange={manejarCambioRegistro}
                />
              </div>
              <div className="form-group">
                <label htmlFor="apellido">Apellido</label>
                <input
                  type="text"
                  id="apellido"
                  name="apellido"
                  value={registro.apellido}
                  onChange={manejarCambioRegistro}
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="fechaNacimiento">Fecha de nacimiento</label>
              <input
                type="date"
                id="fechaNacimiento"
                name="fechaNacimiento"
                value={registro.fechaNacimiento}
                onChange={manejarCambioRegistro}
              />
            </div>

            <div className="form-group">
              <label htmlFor="email">Email</label>
              <input
                type="email"
                id="email"
                name="email"
                placeholder="tucorreo@ejemplo.com"
                value={registro.email}
                onChange={manejarCambioRegistro}
              />
            </div>

            <div className="form-group">
              <label htmlFor="telefono">Teléfono</label>
              <input
                type="tel"
                id="telefono"
                name="telefono"
                placeholder="+56912345678"
                value={registro.telefono}
                onChange={manejarCambioRegistro}
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="contrasena">Contraseña</label>
                <input
                  type="password"
                  id="contrasena"
                  name="contrasena"
                  value={registro.contrasena}
                  onChange={manejarCambioRegistro}
                />
              </div>
              <div className="form-group">
                <label htmlFor="confirmar">Confirmar contraseña</label>
                <input
                  type="password"
                  id="confirmar"
                  name="confirmar"
                  value={registro.confirmar}
                  onChange={manejarCambioRegistro}
                />
              </div>
            </div>

            <button type="submit" className="btn-registrar" disabled={cargando}>
              {cargando ? 'Registrando...' : 'Registrarte'}
            </button>
            <p className={`form-message ${esError ? 'error' : ''}`}>{mensaje}</p>
            <Link to="/team" target="_blank" rel="noopener noreferrer" className="team-link">
              Nuestro team
            </Link>
          </form>
        ) : (
          <form onSubmit={manejarLogin} noValidate>
            <div className="form-group">
              <label htmlFor="login-email">Email</label>
              <input
                type="email"
                id="login-email"
                name="email"
                placeholder="tucorreo@ejemplo.com"
                value={login.email}
                onChange={manejarCambioLogin}
              />
            </div>

            <div className="form-group">
              <label htmlFor="login-contrasena">Contraseña</label>
              <input
                type="password"
                id="login-contrasena"
                name="contrasena"
                value={login.contrasena}
                onChange={manejarCambioLogin}
              />
            </div>

            <button type="submit" className="btn-registrar" disabled={cargando}>
              {cargando ? 'Ingresando...' : 'Iniciar sesión'}
            </button>
            <p className={`form-message ${esError ? 'error' : ''}`}>{mensaje}</p>
            <Link to="/team" target="_blank" rel="noopener noreferrer" className="team-link">
              Nuestro team
            </Link>
          </form>
        )}
      </div>
    </section>
  )
}

export default Registro
