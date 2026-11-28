import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import cliente, { mensajeError } from '../api/cliente'
import { fecha } from '../components/formato'

export default function Feed() {
  const [params, setParams] = useSearchParams()
  const etiqueta = params.get('etiqueta') ?? ''
  const q = params.get('q') ?? ''
  const pagina = Number(params.get('page') ?? 0)

  const [etiquetas, setEtiquetas] = useState([])
  const [resultado, setResultado] = useState(null)
  const [error, setError] = useState('')
  const [texto, setTexto] = useState(q)

  useEffect(() => {
    cliente.get('/api/etiquetas').then((r) => setEtiquetas(r.data)).catch(() => {})
  }, [])

  useEffect(() => {
    cliente
      .get('/api/preguntas', { params: { etiqueta: etiqueta || undefined, q: q || undefined, page: pagina, size: 20 } })
      .then((r) => { setResultado(r.data); setError('') })
      .catch((e) => setError(mensajeError(e)))
  }, [etiqueta, q, pagina])

  function cambiar(nuevos) {
    const p = { etiqueta, q, ...nuevos }
    setParams(Object.fromEntries(Object.entries(p).filter(([, v]) => v !== '' && v !== undefined && v !== 0)))
  }

  return (
    <div className="feed">
      <aside className="lateral">
        <h2>Etiquetas</h2>
        <button className={!etiqueta ? 'filtro activo' : 'filtro'} onClick={() => cambiar({ etiqueta: '', page: 0 })}>Todas</button>
        {etiquetas.map((e) => (
          <button key={e.id} className={etiqueta === e.nombre ? 'filtro activo' : 'filtro'}
            onClick={() => cambiar({ etiqueta: e.nombre, page: 0 })}>
            {e.nombre}
          </button>
        ))}
      </aside>
      <section>
        <form className="buscador" onSubmit={(e) => { e.preventDefault(); cambiar({ q: texto.trim(), page: 0 }) }}>
          <input placeholder="Buscar en títulos y contenido" value={texto} onChange={(e) => setTexto(e.target.value)} />
          <button className="boton">Buscar</button>
        </form>
        {error && <p className="error">{error}</p>}
        {resultado && (
          <>
            <p className="nota">{resultado.total} pregunta{resultado.total === 1 ? '' : 's'}{etiqueta && ` en ${etiqueta}`}{q && ` con "${q}"`}</p>
            {resultado.contenido.length === 0 && <p className="vacio">No hay preguntas con ese filtro.</p>}
            <ul className="lista">
              {resultado.contenido.map((p) => (
                <li key={p.id} className="tarjeta pregunta-resumen">
                  <div className={p.resuelta ? 'contador resuelta' : 'contador'}>
                    <strong>{p.respuestas}</strong>
                    <span>{p.respuestas === 1 ? 'respuesta' : 'respuestas'}</span>
                  </div>
                  <div>
                    <Link to={`/preguntas/${p.id}`} className="titulo">{p.titulo}</Link>
                    <p className="extracto">{p.extracto}</p>
                    <div className="meta">
                      {p.etiquetas.map((e) => <span key={e.id} className="etiqueta">{e.nombre}</span>)}
                      <span className="autor"><Link to={`/p/${p.autor.slug}`}>{p.autor.nombre}</Link> · {fecha(p.creadoEn)}</span>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
            {resultado.totalPaginas > 1 && (
              <div className="paginacion">
                <button className="boton-secundario" disabled={pagina === 0} onClick={() => cambiar({ page: pagina - 1 })}>Anterior</button>
                <span>Página {pagina + 1} de {resultado.totalPaginas}</span>
                <button className="boton-secundario" disabled={pagina + 1 >= resultado.totalPaginas} onClick={() => cambiar({ page: pagina + 1 })}>Siguiente</button>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  )
}
