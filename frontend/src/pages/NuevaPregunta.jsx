import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import cliente, { mensajeError } from '../api/cliente'
import SubirImagenes from '../components/SubirImagenes.jsx'

export default function NuevaPregunta() {
  const navegar = useNavigate()
  const [etiquetas, setEtiquetas] = useState([])
  const [titulo, setTitulo] = useState('')
  const [contenido, setContenido] = useState('')
  const [elegidas, setElegidas] = useState([])
  const [adjuntos, setAdjuntos] = useState([])
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    cliente.get('/api/etiquetas').then((r) => setEtiquetas(r.data))
  }, [])

  function alternar(id) {
    if (elegidas.includes(id)) setElegidas(elegidas.filter((x) => x !== id))
    else if (elegidas.length < 5) setElegidas([...elegidas, id])
  }

  async function enviar(e) {
    e.preventDefault()
    if (elegidas.length === 0) return setError('Elige al menos una etiqueta')
    setEnviando(true)
    setError('')
    try {
      const { data } = await cliente.post('/api/preguntas', {
        titulo, contenido, etiquetaIds: elegidas, adjuntoIds: adjuntos.map((a) => a.id),
      })
      navegar(`/preguntas/${data.id}`)
    } catch (err) {
      setError(mensajeError(err))
      setEnviando(false)
    }
  }

  return (
    <form className="tarjeta formulario" onSubmit={enviar}>
      <h1>Nueva pregunta</h1>
      <label>Título<input value={titulo} onChange={(e) => setTitulo(e.target.value)} required minLength={10} maxLength={200}
        placeholder="Resume tu duda en una línea" /></label>
      <label>Detalle<textarea rows={8} value={contenido} onChange={(e) => setContenido(e.target.value)} required
        placeholder="Qué intentaste, qué error sale y qué esperabas" /></label>
      <div>
        <span className="etiqueta-campo">Etiquetas ({elegidas.length}/5)</span>
        <div className="selector-etiquetas">
          {etiquetas.map((e) => (
            <button type="button" key={e.id} className={elegidas.includes(e.id) ? 'etiqueta elegida' : 'etiqueta'}
              onClick={() => alternar(e.id)}>{e.nombre}</button>
          ))}
        </div>
      </div>
      <SubirImagenes adjuntos={adjuntos} onCambio={setAdjuntos} />
      {error && <p className="error">{error}</p>}
      <button className="boton" disabled={enviando}>{enviando ? 'Publicando...' : 'Publicar pregunta'}</button>
    </form>
  )
}
