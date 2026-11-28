import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth.jsx'
import { mensajeError } from '../api/cliente'

export default function Registro() {
  const { registro } = useAuth()
  const navegar = useNavigate()
  const [datos, setDatos] = useState({ nombre: '', email: '', password: '', rol: 'ALUMNO', carrera: '', codigoDocente: '' })
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)
  const campo = (k) => (e) => setDatos({ ...datos, [k]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setEnviando(true)
    setError('')
    try {
      await registro(datos)
      navegar('/')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className="tarjeta formulario angosto" onSubmit={enviar}>
      <h1>Crear cuenta</h1>
      <label>Nombre completo<input value={datos.nombre} onChange={campo('nombre')} required maxLength={120} /></label>
      <label>Correo<input type="email" value={datos.email} onChange={campo('email')} required /></label>
      <label>Contraseña<input type="password" value={datos.password} onChange={campo('password')} required minLength={8} /></label>
      <label>Carrera<input value={datos.carrera} onChange={campo('carrera')} maxLength={80} /></label>
      <fieldset className="opciones">
        <legend>Soy</legend>
        <label><input type="radio" checked={datos.rol === 'ALUMNO'} onChange={() => setDatos({ ...datos, rol: 'ALUMNO' })} /> Alumno</label>
        <label><input type="radio" checked={datos.rol === 'DOCENTE'} onChange={() => setDatos({ ...datos, rol: 'DOCENTE' })} /> Docente</label>
      </fieldset>
      {datos.rol === 'DOCENTE' && (
        <label>Código de docente<input value={datos.codigoDocente} onChange={campo('codigoDocente')} required /></label>
      )}
      {error && <p className="error">{error}</p>}
      <button className="boton" disabled={enviando}>{enviando ? 'Creando...' : 'Crear cuenta'}</button>
      <p className="nota">¿Ya tienes cuenta? <Link to="/login">Ingresa</Link></p>
    </form>
  )
}
