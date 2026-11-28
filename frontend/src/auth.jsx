import { createContext, useContext, useState } from 'react'
import cliente from './api/cliente'

const AuthContext = createContext(null)

function leerUsuario() {
  try {
    return JSON.parse(localStorage.getItem('sb_usuario'))
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(leerUsuario)

  function guardarSesion({ token, usuario }) {
    localStorage.setItem('sb_token', token)
    localStorage.setItem('sb_usuario', JSON.stringify(usuario))
    setUsuario(usuario)
  }

  async function login(email, password) {
    const { data } = await cliente.post('/api/auth/login', { email, password })
    guardarSesion(data)
  }

  async function registro(datos) {
    const { data } = await cliente.post('/api/auth/registro', datos)
    guardarSesion(data)
  }

  function salir() {
    localStorage.removeItem('sb_token')
    localStorage.removeItem('sb_usuario')
    setUsuario(null)
  }

  return (
    <AuthContext.Provider value={{ usuario, login, registro, salir }}>{children}</AuthContext.Provider>
  )
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
