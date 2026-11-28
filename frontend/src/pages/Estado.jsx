import { useCallback, useEffect, useState } from 'react'
import cliente, { mensajeError } from '../api/cliente'

const PETICIONES = 20

function duracion(segundos) {
  const h = Math.floor(segundos / 3600)
  const m = Math.floor((segundos % 3600) / 60)
  return h > 0 ? `${h} h ${m} min` : `${m} min ${segundos % 60} s`
}

/** Muestra dónde corre la aplicación y deja comprobar el balanceo de carga. */
export default function Estado() {
  const [estado, setEstado] = useState(null)
  const [error, setError] = useState('')
  const [conteo, setConteo] = useState(null)
  const [probando, setProbando] = useState(false)

  const cargar = useCallback(() => {
    cliente.get('/api/estado')
      .then((r) => { setEstado(r.data); setError('') })
      .catch((e) => setError(mensajeError(e)))
  }, [])

  useEffect(() => { cargar() }, [cargar])

  async function probarBalanceo() {
    setProbando(true)
    const veces = {}
    for (let i = 0; i < PETICIONES; i++) {
      try {
        const r = await cliente.get('/api/estado', { params: { n: Date.now() + i } })
        const quien = r.headers['x-instancia'] ?? 'desconocida'
        veces[quien] = (veces[quien] ?? 0) + 1
      } catch {
        veces['error'] = (veces['error'] ?? 0) + 1
      }
    }
    setConteo(veces)
    setProbando(false)
    cargar()
  }

  if (error) return <p className="error">{error}</p>
  if (!estado) return <p className="nota">Consultando...</p>

  const filas = [
    ['Entorno', estado.entorno === 'AWS' ? 'Amazon Web Services' : 'Local (equipo de desarrollo)'],
    ['Instancia', estado.instancia],
    ['Zona de disponibilidad', estado.zona ?? '—'],
    ['Región', estado.region ?? '—'],
    ['Versión', estado.version],
    ['Activa desde hace', duracion(estado.segundosActivo)],
    ['Base de datos', `${estado.baseDatos.tipo} ${estado.baseDatos.version ?? ''}`],
    ['Conexión a la base', estado.baseDatos.conectada ? `OK (${estado.baseDatos.latenciaMs} ms)` : 'Sin conexión'],
    ['Archivos adjuntos', estado.almacenamiento],
  ]

  return (
    <div className="estado">
      <div className="cabecera-detalle">
        <h1>Estado del sistema</h1>
        <span className={estado.baseDatos.conectada ? 'sello' : 'sello sello-mal'}>
          {estado.baseDatos.conectada ? 'Operativo' : 'Con fallas'}
        </span>
      </div>
      <div className="tarjeta">
        <table className="tabla-estado">
          <tbody>
            {filas.map(([k, v]) => <tr key={k}><th>{k}</th><td>{v}</td></tr>)}
          </tbody>
        </table>
        <button className="boton-secundario" onClick={cargar}>Actualizar</button>
      </div>

      <h2>Balanceo de carga</h2>
      <div className="tarjeta">
        <p className="nota">
          Envía {PETICIONES} peticiones seguidas y cuenta qué servidor respondió cada una.
          Con una sola instancia todas salen del mismo; cuando el Auto Scaling agrega otra, el balanceador las reparte.
        </p>
        <button className="boton" onClick={probarBalanceo} disabled={probando}>
          {probando ? 'Enviando...' : `Enviar ${PETICIONES} peticiones`}
        </button>
        {conteo && (
          <ul className="reparto">
            {Object.entries(conteo).map(([quien, n]) => (
              <li key={quien}>
                <code>{quien}</code>
                <span className="barra-reparto" style={{ width: `${(n / PETICIONES) * 100}%` }} />
                <strong>{n}</strong>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
