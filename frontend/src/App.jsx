import { Link, Navigate, NavLink, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth.jsx'
import Feed from './pages/Feed.jsx'
import DetallePregunta from './pages/DetallePregunta.jsx'
import NuevaPregunta from './pages/NuevaPregunta.jsx'
import Login from './pages/Login.jsx'
import Registro from './pages/Registro.jsx'
import Portafolio from './pages/Portafolio.jsx'
import Estado from './pages/Estado.jsx'
import PiePagina from './components/PiePagina.jsx'

function Privada({ children }) {
  const { usuario } = useAuth()
  return usuario ? children : <Navigate to="/login" replace />
}

export default function App() {
  const { usuario, salir } = useAuth()
  return (
    <>
      <header className="barra">
        <div className="contenedor barra-interior">
          <Link to="/" className="marca">StudyBuddy</Link>
          <nav>
            <NavLink to="/" end>Preguntas</NavLink>
            {usuario && <NavLink to="/preguntar">Preguntar</NavLink>}
            {usuario && <NavLink to={`/p/${usuario.slug}`}>Mi portafolio</NavLink>}
          </nav>
          <div className="sesion">
            {usuario ? (
              <>
                <span className="quien">
                  {usuario.nombre} <span className={`rol rol-${usuario.rol.toLowerCase()}`}>{usuario.rol}</span>
                </span>
                <button className="boton-texto" onClick={salir}>Salir</button>
              </>
            ) : (
              <>
                <Link to="/login">Ingresar</Link>
                <Link to="/registro" className="boton">Crear cuenta</Link>
              </>
            )}
          </div>
        </div>
      </header>
      <main className="contenedor">
        <Routes>
          <Route path="/" element={<Feed />} />
          <Route path="/preguntas/:id" element={<DetallePregunta />} />
          <Route path="/preguntar" element={<Privada><NuevaPregunta /></Privada>} />
          <Route path="/login" element={<Login />} />
          <Route path="/registro" element={<Registro />} />
          <Route path="/p/:slug" element={<Portafolio />} />
          <Route path="/estado" element={<Estado />} />
          <Route path="*" element={<p className="vacio">Esta página no existe. <Link to="/">Volver al inicio</Link></p>} />
        </Routes>
      </main>
      <PiePagina />
    </>
  )
}
