import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useCart } from '../hooks/useCarts'
import {
  EVENTO_SESION_CLIENTE_CAMBIADA,
  cerrarSesionCliente,
  haySesionCliente,
  obtenerDatosCliente,
} from '../utils/sesionCliente'

function IconoCarrito() {
  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 24 24"
      width="26"
      height="26"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <circle cx="9" cy="21" r="1" />
      <circle cx="20" cy="21" r="1" />
      <path d="M1 1h4l2.7 13.4a2 2 0 0 0 2 1.6h9.7a2 2 0 0 0 2-1.6L23 6H6" />
    </svg>
  )
}

function IconoCompras() {
  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 24 24"
      width="24"
      height="24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d="M6 2h12v20l-3-2-3 2-3-2-3 2V2z" />
      <path d="M9 8h6M9 12h6" />
    </svg>
  )
}

function Header() {
  const { cantidadTotal } = useCart()
  const [cliente, setCliente] = useState(() =>
    haySesionCliente() ? obtenerDatosCliente() : null,
  )

  useEffect(() => {
    function actualizarSesion() {
      setCliente(haySesionCliente() ? obtenerDatosCliente() : null)
    }

    window.addEventListener(EVENTO_SESION_CLIENTE_CAMBIADA, actualizarSesion)
    return () => window.removeEventListener(EVENTO_SESION_CLIENTE_CAMBIADA, actualizarSesion)
  }, [])

  function cerrarSesion() {
    cerrarSesionCliente()
    setCliente(null)
  }

  return (
    <header>
      <Link to="/" className="logo">
        <span className="level-up">LEVEL-UP</span>
        <span className="gamer">GAMER</span>
      </Link>
      <nav>
        <ul>
          <li><Link to="/">Inicio</Link></li>
          <li><Link to="/productos">Productos</Link></li>
          <li>
            {cliente ? (
              <span className="cliente-nombre">Hola, {cliente.nombre}</span>
            ) : (
              <Link to="/registro">Regístrate</Link>
            )}
          </li>
          <li>
            {cliente ? (
              <button type="button" className="cliente-logout" onClick={cerrarSesion}>
                Cerrar sesión
              </button>
            ) : (
              <Link to="/registro" state={{ modo: 'login' }}>Iniciar sesión</Link>
            )}
          </li>
          <li><Link to="/#proximo-evento">Eventos</Link></li>
          {cliente && (
            <li>
              <Link to="/mis-compras" className="mis-compras-link" aria-label="Mis compras">
                <IconoCompras />
                <span>Mis compras</span>
              </Link>
            </li>
          )}
          <li>
            <Link
              to="/carrito"
              className="cart-link"
              aria-label={`Carrito de compras, ${cantidadTotal} productos`}
            >
              <IconoCarrito />
              {cantidadTotal > 0 && (
                <span className="cart-badge">
                  {cantidadTotal > 99 ? '99+' : cantidadTotal}
                </span>
              )}
            </Link>
          </li>
        </ul>
      </nav>
    </header>
  )
}

export default Header
