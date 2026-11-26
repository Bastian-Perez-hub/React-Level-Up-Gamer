import { useEffect } from 'react'
import { Routes, Route, useLocation, useNavigate } from 'react-router-dom'
import Header from './components/Header'
import Footer from './components/Footer'
import Inicio from './pages/Inicio'
import Productos from './pages/Productos'
import Registro from './pages/Registro'
import Carrito from './pages/Carrito'
import AdminProductos from './pages/AdminProductos'
import AdminVentas from './pages/AdminVentas'
import AdminUsuarios from './pages/AdminUsuarios'
import LoginTeam from './pages/LoginTeam'
import MisCompras from './pages/MisCompras'
import RutaTeam from './components/RutaTeam'
import RutaAdmin from './components/RutaAdmin'
import RutaCliente from './components/RutaCliente'
import { EVENTO_SESION_EXPIRADA, EVENTO_SESION_CLIENTE_EXPIRADA } from './services/api'
import { EVENTO_SESION_CLIENTE_CAMBIADA, haySesionCliente } from './utils/sesionCliente'

function App() {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const esAdmin = pathname.startsWith('/admin')

  // api.js avisa cuando una respuesta 401 cerró una sesión; redirigimos sin recargar.
  useEffect(() => {
    function manejarSesionExpirada() {
      navigate('/team', { replace: true })
    }

    function manejarSesionClienteExpirada() {
      navigate('/registro', { replace: true, state: { modo: 'login' } })
    }

    function manejarCambioSesionCliente() {
      if (pathname === '/mis-compras' && !haySesionCliente()) {
        navigate('/registro', { replace: true, state: { modo: 'login' } })
      }
    }

    window.addEventListener(EVENTO_SESION_EXPIRADA, manejarSesionExpirada)
    window.addEventListener(EVENTO_SESION_CLIENTE_EXPIRADA, manejarSesionClienteExpirada)
    window.addEventListener(EVENTO_SESION_CLIENTE_CAMBIADA, manejarCambioSesionCliente)
    return () => {
      window.removeEventListener(EVENTO_SESION_EXPIRADA, manejarSesionExpirada)
      window.removeEventListener(EVENTO_SESION_CLIENTE_EXPIRADA, manejarSesionClienteExpirada)
      window.removeEventListener(EVENTO_SESION_CLIENTE_CAMBIADA, manejarCambioSesionCliente)
    }
  }, [navigate, pathname])

  return (
    <>
      {!esAdmin && <Header />}
      <main>
        <Routes>
          <Route path="/" element={<Inicio />} />
          <Route path="/productos" element={<Productos />} />
          <Route path="/registro" element={<Registro />} />
          <Route path="/carrito" element={<Carrito />} />
          <Route
            path="/mis-compras"
            element={<RutaCliente><MisCompras /></RutaCliente>}
          />
          <Route
            path="/admin/productos"
            element={<RutaTeam><AdminProductos /></RutaTeam>}
          />
          <Route
            path="/admin/ventas"
            element={<RutaTeam><AdminVentas /></RutaTeam>}
          />
          <Route
            path="/admin/usuarios"
            element={<RutaAdmin><AdminUsuarios /></RutaAdmin>}
          />
          <Route path="/team" element={<LoginTeam />} />
        </Routes>
      </main>
      {!esAdmin && <Footer />}
    </>
  )
}

export default App
