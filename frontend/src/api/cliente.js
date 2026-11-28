import axios from 'axios'
import { registrarInstancia } from './instancia'

export const API_URL = import.meta.env.VITE_API_URL ?? ''

const cliente = axios.create({ baseURL: API_URL })

cliente.interceptors.request.use((config) => {
  const token = localStorage.getItem('sb_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

cliente.interceptors.response.use(
  (r) => {
    registrarInstancia(r.headers['x-instancia'])
    return r
  },
  (error) => {
    registrarInstancia(error.response?.headers?.['x-instancia'])
    if (error.response?.status === 401 && localStorage.getItem('sb_token')) {
      localStorage.removeItem('sb_token')
      localStorage.removeItem('sb_usuario')
      window.location.assign('/login?expirado=1')
    }
    return Promise.reject(error)
  },
)

/** Mensaje legible a partir del error del backend. */
export function mensajeError(error) {
  const datos = error.response?.data
  if (datos?.campos) {
    return Object.entries(datos.campos)
      .map(([campo, msg]) => `${campo}: ${msg}`)
      .join(' · ')
  }
  return datos?.mensaje ?? 'No se pudo conectar con el servidor'
}

/** Las URLs locales son relativas; las de S3 vienen completas y prefirmadas. */
export async function urlAdjunto(id) {
  const { data } = await cliente.get(`/api/adjuntos/${id}/url`)
  return data.url.startsWith('http') ? data.url : `${API_URL}${data.url}`
}

export default cliente
