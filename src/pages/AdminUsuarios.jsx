import { useEffect, useState } from 'react'
import AdminNav from '../components/AdminNav'
import { crearUsuarioTeam, obtenerUsuariosTeam } from '../services/usuarioTeamServices'

const FORMULARIO_VACIO = { usuario: '', contrasena: '' }

function AdminUsuarios() {
  const [usuarios, setUsuarios] = useState([])
  const [formulario, setFormulario] = useState(FORMULARIO_VACIO)
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [esError, setEsError] = useState(false)

  useEffect(() => {
    obtenerUsuariosTeam()
      .then((datos) => setUsuarios(datos))
      .catch((error) => {
        setMensaje(`No se pudieron cargar los usuarios: ${error.message}`)
        setEsError(true)
      })
      .finally(() => setCargando(false))
  }, [])

  async function recargar() {
    const datos = await obtenerUsuariosTeam()
    setUsuarios(datos)
  }

  function manejarCambio(evento) {
    setFormulario({ ...formulario, [evento.target.name]: evento.target.value })
  }

  async function manejarEnvio(evento) {
    evento.preventDefault()

    const usuario = formulario.usuario.trim()
    const contrasena = formulario.contrasena

    // Las mismas longitudes que valida el backend.
    if (usuario.length < 3 || usuario.length > 50) {
      setMensaje('El usuario debe tener entre 3 y 50 caracteres')
      setEsError(true)
      return
    }

    if (contrasena.length < 6 || contrasena.length > 72) {
      setMensaje('La contraseña debe tener entre 6 y 72 caracteres')
      setEsError(true)
      return
    }

    setGuardando(true)
    setMensaje('')

    try {
      await crearUsuarioTeam({ usuario, contrasena })
      setMensaje(`Usuario ${usuario} creado correctamente`)
      setEsError(false)
      setFormulario(FORMULARIO_VACIO)
      await recargar()
    } catch (error) {
      setMensaje(error.message)
      setEsError(true)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <>
      <h2 className="section-title">Usuarios del equipo</h2>
      <AdminNav />

      <section className="admin-form">
        <h3>Nuevo usuario del team</h3>

        <form onSubmit={manejarEnvio} noValidate>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="usuario">Usuario</label>
              <input
                type="text"
                id="usuario"
                name="usuario"
                placeholder="Ej: pedro"
                value={formulario.usuario}
                onChange={manejarCambio}
              />
            </div>
            <div className="form-group">
              <label htmlFor="contrasena">Contraseña</label>
              <input
                type="password"
                id="contrasena"
                name="contrasena"
                value={formulario.contrasena}
                onChange={manejarCambio}
              />
            </div>
          </div>

          <div className="admin-form-buttons">
            <button type="submit" className="btn" disabled={guardando}>
              {guardando ? 'Creando...' : 'Crear usuario'}
            </button>
          </div>
        </form>
      </section>

      {mensaje !== '' && (
        <p className={`admin-message${esError ? ' error' : ''}`}>{mensaje}</p>
      )}

      {cargando ? (
        <p className="section-title">Cargando usuarios...</p>
      ) : (
        <div className="admin-container">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Usuario</th>
                <th>Rol</th>
              </tr>
            </thead>
            <tbody>
              {usuarios.length === 0 ? (
                <tr>
                  <td colSpan="2">No hay usuarios registrados</td>
                </tr>
              ) : (
                usuarios.map((usuario) => (
                  <tr key={usuario.id}>
                    <td>{usuario.usuario}</td>
                    <td>{usuario.rol}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}

export default AdminUsuarios
