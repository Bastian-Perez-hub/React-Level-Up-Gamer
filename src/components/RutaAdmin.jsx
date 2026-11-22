import { Navigate } from 'react-router-dom'
import { esAdminTeam, haySesionTeam } from '../utils/sesionTeam'

// Primero exige sesión y luego el rol ADMIN; TEAM vuelve al panel de productos.
function RutaAdmin({ children }) {
  if (!haySesionTeam()) {
    return <Navigate to="/team" replace />
  }

  if (!esAdminTeam()) {
    return <Navigate to="/admin/productos" replace />
  }

  return children
}

export default RutaAdmin
