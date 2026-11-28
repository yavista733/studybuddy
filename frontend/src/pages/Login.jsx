import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../auth.jsx'
import { mensajeError } from '../api/cliente'

export default function Login() {
  const { login } = useAuth()
  const navegar = useNavigate()
  const [params] = useSearchParams()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(e) {
    e.preventDefault()
    setEnviando(true)
    setError('')
    try {
      await login(email, password)
      navegar('/')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className="tarjeta formulario angosto" onSubmit={enviar}>
      <h1>Ingresar</h1>
      {params.get('expirado') && <p className="aviso">Tu sesión venció. Vuelve a ingresar.</p>}
      <label>Correo<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus /></label>
      <label>Contraseña<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required /></label>
      {error && <p className="error">{error}</p>}
      <button className="boton" disabled={enviando}>{enviando ? 'Ingresando...' : 'Ingresar'}</button>
      <p className="nota">¿No tienes cuenta? <Link to="/registro">Créala aquí</Link></p>
    </form>
  )
}
