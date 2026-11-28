import { useSyncExternalStore } from 'react'
import { Link } from 'react-router-dom'
import { instanciaActual, suscribir } from '../api/instancia'

export default function PiePagina() {
  const instancia = useSyncExternalStore(suscribir, instanciaActual)
  return (
    <footer className="pie">
      <div className="contenedor pie-interior">
        <span>StudyBuddy</span>
        <span className="pie-instancia">
          {instancia ? <>Atendido por <code>{instancia}</code></> : 'Sin respuesta del servidor todavía'}
          {' · '}
          <Link to="/estado">Estado del sistema</Link>
        </span>
      </div>
    </footer>
  )
}
