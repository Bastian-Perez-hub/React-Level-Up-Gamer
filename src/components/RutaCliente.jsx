import { Navigate } from 'react-router-dom'
import { haySesionCliente } from '../utils/sesionCliente'

// El historial y la compra exigen sesión de cliente.
function RutaCliente({ children }) {
  if (!haySesionCliente()) {
    return (
      <Navigate
        to="/registro"
        replace
        state={{ modo: 'login' }}
      />
    )
  }
  return children
}

export default RutaCliente
