import { useState } from 'react'
import cliente, { mensajeError } from '../api/cliente'

const TIPOS = ['image/png', 'image/jpeg', 'image/webp']
const MAXIMO = 5 * 1024 * 1024

/** Sube cada imagen al elegirla y devuelve sus ids al formulario padre. */
export default function SubirImagenes({ adjuntos, onCambio }) {
  const [subiendo, setSubiendo] = useState(false)
  const [error, setError] = useState('')

  async function elegir(e) {
    const archivo = e.target.files?.[0]
    e.target.value = ''
    if (!archivo) return
    if (!TIPOS.includes(archivo.type)) return setError('Solo PNG, JPG o WEBP')
    if (archivo.size > MAXIMO) return setError('La imagen supera los 5 MB')
    setError('')
    setSubiendo(true)
    try {
      const datos = new FormData()
      datos.append('archivo', archivo)
      const { data } = await cliente.post('/api/adjuntos', datos)
      onCambio([...adjuntos, data])
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setSubiendo(false)
    }
  }

  return (
    <div className="subir">
      {adjuntos.map((a) => (
        <span key={a.id} className="chip">
          {a.nombre}
          <button type="button" onClick={() => onCambio(adjuntos.filter((x) => x.id !== a.id))} aria-label="Quitar">×</button>
        </span>
      ))}
      {adjuntos.length < 5 && (
        <label className="boton-secundario">
          {subiendo ? 'Subiendo...' : 'Adjuntar imagen'}
          <input type="file" accept={TIPOS.join(',')} onChange={elegir} disabled={subiendo} hidden />
        </label>
      )}
      {error && <span className="error-linea">{error}</span>}
    </div>
  )
}
