import { NavLink, useNavigate } from 'react-router-dom'
import { cerrarSesionTeam, esAdminTeam, obtenerUsuarioTeam } from '../utils/sesionTeam'

function AdminNav() {
  const navigate = useNavigate()
  const usuario = obtenerUsuarioTeam()
  const admin = esAdminTeam()

  function salir() {
    cerrarSesionTeam()
    navigate('/team')
  }

  return (
    <nav className="admin-nav">
      <NavLink to="/admin/productos" className="admin-nav-link">Productos</NavLink>
      <NavLink to="/admin/ventas" className="admin-nav-link">Ventas</NavLink>
      {admin && (
        <NavLink to="/admin/usuarios" className="admin-nav-link">Usuarios</NavLink>
      )}
      {usuario && <span className="admin-nav-user">{usuario}</span>}
      <button type="button" className="btn-secondary" onClick={salir}>Cerrar sesión</button>
    </nav>
  )
}

export default AdminNav
