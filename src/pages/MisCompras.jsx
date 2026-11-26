import { useEffect, useState } from 'react'
import { obtenerMisCompras } from '../services/compraServices'
import { obtenerProductos } from '../services/productoServices'

function formatearPesos(valor) {
  return `$${Number(valor).toLocaleString('es-CL')}`
}

function formatearFecha(fechaIso) {
  return new Date(fechaIso).toLocaleString('es-CL', {
    dateStyle: 'short',
    timeStyle: 'short',
  })
}

function MisCompras() {
  const [compras, setCompras] = useState([])
  const [nombres, setNombres] = useState({}) // codigo -> nombre del producto
  const [cargando, setCargando] = useState(true)
  const [mensaje, setMensaje] = useState('')
  const [abierta, setAbierta] = useState(null)

  useEffect(() => {
    let activo = true

    obtenerMisCompras()
      .then((datos) => {
        if (activo) setCompras(datos)
      })
      .catch((error) => {
        if (activo) setMensaje(`No se pudieron cargar tus compras: ${error.message}`)
      })
      .finally(() => {
        if (activo) setCargando(false)
      })

    // Los nombres son un extra: si falla, se muestran solo los códigos.
    obtenerProductos()
      .then((productos) => {
        if (!activo) return
        const mapa = {}
        productos.forEach((producto) => {
          mapa[producto.codigo] = producto.nombre
        })
        setNombres(mapa)
      })
      .catch(() => {})

    return () => {
      activo = false
    }
  }, [])

  const totalGastado = compras.reduce((suma, compra) => suma + compra.total, 0)
  const unidadesCompradas = compras.reduce(
    (suma, compra) => suma + compra.items.reduce((subsuma, item) => subsuma + item.cantidad, 0),
    0,
  )

  function alternarDetalle(id) {
    setAbierta(abierta === id ? null : id)
  }

  return (
    <>
      <h2 className="section-title">Mis compras</h2>

      {mensaje !== '' && <p className="admin-message error">{mensaje}</p>}

      {cargando ? (
        <p className="section-title">Cargando compras...</p>
      ) : (
        <>
          <section className="admin-resumen">
            <div className="admin-resumen-card">
              <span>Compras</span>
              <strong>{compras.length}</strong>
            </div>
            <div className="admin-resumen-card">
              <span>Unidades compradas</span>
              <strong>{unidadesCompradas}</strong>
            </div>
            <div className="admin-resumen-card">
              <span>Total gastado</span>
              <strong>{formatearPesos(totalGastado)}</strong>
            </div>
          </section>

          <div className="admin-container">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>N°</th>
                  <th>Fecha</th>
                  <th>Productos</th>
                  <th>Total</th>
                  <th>Detalle</th>
                </tr>
              </thead>
              <tbody>
                {compras.length === 0 ? (
                  <tr>
                    <td colSpan="5">Aún no tienes compras registradas</td>
                  </tr>
                ) : (
                  compras.map((compra) => (
                    <FilaCompra
                      key={compra.id}
                      compra={compra}
                      nombres={nombres}
                      abierta={abierta === compra.id}
                      onAlternar={() => alternarDetalle(compra.id)}
                    />
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </>
  )
}

function FilaCompra({ compra, nombres, abierta, onAlternar }) {
  const cantidadItems = compra.items.reduce((suma, item) => suma + item.cantidad, 0)

  return (
    <>
      <tr>
        <td>#{compra.id}</td>
        <td>{formatearFecha(compra.fecha)}</td>
        <td>{cantidadItems}</td>
        <td>{formatearPesos(compra.total)}</td>
        <td>
          <button type="button" className="btn-secondary" onClick={onAlternar}>
            {abierta ? 'Ocultar' : 'Ver'}
          </button>
        </td>
      </tr>
      {abierta && (
        <tr className="admin-detalle">
          <td colSpan="5">
            <ul>
              {compra.items.map((item) => (
                <li key={item.codigo}>
                  {nombres[item.codigo] ?? item.codigo} ({item.codigo}) — {item.cantidad} ×{' '}
                  {formatearPesos(item.precioUnitario)} = {formatearPesos(item.subtotal)}
                </li>
              ))}
            </ul>
          </td>
        </tr>
      )}
    </>
  )
}

export default MisCompras
