import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import cliente, { mensajeError } from '../api/cliente'
import { fecha } from '../components/formato'

/** Página pública (RF-03): se abre sin iniciar sesión. */
export default function Portafolio() {
  const { slug } = useParams()
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    cliente.get(`/api/portafolio/${slug}`).then((r) => { setDatos(r.data); setError('') }).catch((e) => setError(mensajeError(e)))
  }, [slug])

  if (error) return <p className="error">{error}</p>
  if (!datos) return <p className="nota">Cargando...</p>

  return (
    <div className="portafolio">
      <div className="tarjeta perfil">
        <h1>{datos.nombre}</h1>
        <p className="nota">{datos.rol === 'DOCENTE' ? 'Docente' : 'Alumno'}{datos.carrera && ` · ${datos.carrera}`}</p>
        {datos.bio && <p>{datos.bio}</p>}
        <p className="cifra"><strong>{datos.respuestasValidadas}</strong> {datos.respuestasValidadas === 1 ? 'respuesta validada' : 'respuestas validadas'}</p>
        <button className="boton-secundario" onClick={() => navigator.clipboard?.writeText(window.location.href)}>Copiar enlace</button>
      </div>
      {datos.grupos.length === 0 && <p className="vacio">Todavía no hay respuestas validadas.</p>}
      {datos.grupos.map((g) => (
        <section key={g.etiqueta}>
          <h2><span className="etiqueta">{g.etiqueta}</span> {g.aportes.length}</h2>
          <ul className="lista">
            {g.aportes.map((a) => (
              <li key={`${g.etiqueta}-${a.respuestaId}`} className="tarjeta aporte">
                <Link to={`/preguntas/${a.preguntaId}`} className="titulo">{a.preguntaTitulo}</Link>
                <p className="extracto">{a.extracto}</p>
                <span className="nota">Validada el {fecha(a.validadaEn)}</span>
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  )
}
