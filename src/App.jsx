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
import RutaTeam from './components/RutaTeam'
import RutaAdmin from './components/RutaAdmin'
import { EVENTO_SESION_EXPIRADA } from './services/api'

function App() {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const esAdmin = pathname.startsWith('/admin')

  // api.js avisa cuando una respuesta 401 cerró la sesión; redirigimos sin recargar.
  useEffect(() => {
    function manejarSesionExpirada() {
      navigate('/team', { replace: true })
    }

    window.addEventListener(EVENTO_SESION_EXPIRADA, manejarSesionExpirada)
    return () => window.removeEventListener(EVENTO_SESION_EXPIRADA, manejarSesionExpirada)
  }, [navigate])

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
