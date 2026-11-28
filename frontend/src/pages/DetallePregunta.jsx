import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import cliente, { mensajeError } from '../api/cliente'
import { useAuth } from '../auth.jsx'
import Codigo from '../components/Codigo.jsx'
import Imagen from '../components/Imagen.jsx'
import SubirImagenes from '../components/SubirImagenes.jsx'
import { fecha } from '../components/formato'

const LENGUAJES = ['', 'java', 'javascript', 'python', 'sql', 'xml', 'css', 'bash', 'json']

export default function DetallePregunta() {
  const { id } = useParams()
  const { usuario } = useAuth()
  const navegar = useNavigate()
  const [pregunta, setPregunta] = useState(null)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState('')

  const cargar = useCallback(() => {
    cliente.get(`/api/preguntas/${id}`)
      .then((r) => setPregunta(r.data))
      .catch((e) => setError(mensajeError(e)))
  }, [id])

  useEffect(() => { cargar() }, [cargar])

  async function accion(fn) {
    setAviso('')
    try {
      await fn()
      cargar()
    } catch (e) {
      setAviso(mensajeError(e))
    }
  }

  async function borrarPregunta() {
    if (!window.confirm('¿Borrar esta pregunta?')) return
    try {
      await cliente.delete(`/api/preguntas/${id}`)
      navegar('/')
    } catch (e) {
      setAviso(mensajeError(e))
    }
  }

  if (error) return <p className="error">{error}</p>
  if (!pregunta) return <p className="nota">Cargando...</p>

  const esAutorPregunta = usuario?.id === pregunta.autor.id
  const esDocente = usuario?.rol === 'DOCENTE'

  return (
    <article className="detalle">
      <div className="tarjeta">
        <div className="cabecera-detalle">
          <h1>{pregunta.titulo}</h1>
          {pregunta.resuelta && <span className="sello">Resuelta</span>}
        </div>
        <div className="meta">
          {pregunta.etiquetas.map((e) => <Link key={e.id} to={`/?etiqueta=${encodeURIComponent(e.nombre)}`} className="etiqueta">{e.nombre}</Link>)}
          <span className="autor"><Link to={`/p/${pregunta.autor.slug}`}>{pregunta.autor.nombre}</Link> · {fecha(pregunta.creadoEn)}</span>
        </div>
        <p className="contenido">{pregunta.contenido}</p>
        {pregunta.adjuntos.length > 0 && (
          <div className="galeria">{pregunta.adjuntos.map((a) => <Imagen key={a.id} adjunto={a} />)}</div>
        )}
        {(esAutorPregunta || esDocente) && (
          <div className="acciones"><button className="boton-peligro" onClick={borrarPregunta}>Borrar pregunta</button></div>
        )}
      </div>

      {aviso && <p className="error">{aviso}</p>}

      <h2>{pregunta.respuestas.length} {pregunta.respuestas.length === 1 ? 'respuesta' : 'respuestas'}</h2>
      {pregunta.respuestas.map((r) => {
        const esMia = usuario?.id === r.autor.id
        return (
          <div key={r.id} className={r.validada ? 'tarjeta respuesta validada' : 'tarjeta respuesta'}>
            <div className="votos">
              <button className={r.votadaPorMi ? 'voto activo' : 'voto'} disabled={!usuario || esMia}
                title={esMia ? 'No puedes votar tu respuesta' : r.votadaPorMi ? 'Quitar voto' : 'Votar'}
                onClick={() => accion(() => r.votadaPorMi
                  ? cliente.delete(`/api/respuestas/${r.id}/voto`)
                  : cliente.post(`/api/respuestas/${r.id}/voto`))}>▲</button>
              <strong>{r.votos}</strong>
            </div>
            <div className="cuerpo-respuesta">
              {r.validada && (
                <p className="sello-validada">
                  Validada {r.validadaPor ? `por ${r.validadaPor.nombre}` : 'por la comunidad (5 votos)'}
                </p>
              )}
              <p className="contenido">{r.explicacion}</p>
              {r.codigo && <Codigo codigo={r.codigo} lenguaje={r.lenguaje} />}
              {r.adjuntos.length > 0 && <div className="galeria">{r.adjuntos.map((a) => <Imagen key={a.id} adjunto={a} />)}</div>}
              <div className="meta">
                <span className="autor"><Link to={`/p/${r.autor.slug}`}>{r.autor.nombre}</Link> · {fecha(r.creadoEn)}</span>
                {!r.validada && (esDocente || esAutorPregunta) && (
                  <button className="boton-secundario" onClick={() => accion(() => cliente.post(`/api/respuestas/${r.id}/validar`))}>
                    {esDocente ? 'Validar' : 'Aceptar respuesta'}
                  </button>
                )}
                {(esMia || esDocente) && (
                  <button className="boton-texto" onClick={() => window.confirm('¿Borrar esta respuesta?')
                    && accion(() => cliente.delete(`/api/respuestas/${r.id}`))}>Borrar</button>
                )}
              </div>
            </div>
          </div>
        )
      })}

      {usuario ? <FormRespuesta preguntaId={pregunta.id} alPublicar={cargar} />
        : <p className="nota"><Link to="/login">Ingresa</Link> para responder o votar.</p>}
    </article>
  )
}

function FormRespuesta({ preguntaId, alPublicar }) {
  const [explicacion, setExplicacion] = useState('')
  const [codigo, setCodigo] = useState('')
  const [lenguaje, setLenguaje] = useState('')
  const [adjuntos, setAdjuntos] = useState([])
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(e) {
    e.preventDefault()
    setEnviando(true)
    setError('')
    try {
      await cliente.post(`/api/preguntas/${preguntaId}/respuestas`, {
        explicacion, codigo, lenguaje, adjuntoIds: adjuntos.map((a) => a.id),
      })
      setExplicacion('')
      setCodigo('')
      setLenguaje('')
      setAdjuntos([])
      alPublicar()
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className="tarjeta formulario" onSubmit={enviar}>
      <h2>Tu respuesta</h2>
      <label>Explicación<textarea rows={5} value={explicacion} onChange={(e) => setExplicacion(e.target.value)} required /></label>
      <label>Código (opcional)<textarea rows={6} className="monoespacio" value={codigo} onChange={(e) => setCodigo(e.target.value)} /></label>
      <label>Lenguaje
        <select value={lenguaje} onChange={(e) => setLenguaje(e.target.value)}>
          {LENGUAJES.map((l) => <option key={l} value={l}>{l || 'Detectar automáticamente'}</option>)}
        </select>
      </label>
      <SubirImagenes adjuntos={adjuntos} onCambio={setAdjuntos} />
      {error && <p className="error">{error}</p>}
      <button className="boton" disabled={enviando}>{enviando ? 'Publicando...' : 'Publicar respuesta'}</button>
    </form>
  )
}
