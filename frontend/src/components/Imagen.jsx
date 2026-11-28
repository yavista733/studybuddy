import { useEffect, useState } from 'react'
import { urlAdjunto } from '../api/cliente'

/** Pide la URL al backend (en AWS es una URL prefirmada de S3 válida 15 minutos). */
export default function Imagen({ adjunto }) {
  const [url, setUrl] = useState(null)
  useEffect(() => {
    let vigente = true
    urlAdjunto(adjunto.id).then((u) => vigente && setUrl(u)).catch(() => {})
    return () => {
      vigente = false
    }
  }, [adjunto.id])
  if (!url) return <div className="imagen-cargando">{adjunto.nombre}</div>
  return (
    <a href={url} target="_blank" rel="noreferrer" className="imagen">
      <img src={url} alt={adjunto.nombre} loading="lazy" />
    </a>
  )
}
