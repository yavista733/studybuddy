// Guarda la última instancia que respondió (cabecera X-Instancia del backend).
let actual = null
const oyentes = new Set()

export function registrarInstancia(valor) {
  if (valor && valor !== actual) {
    actual = valor
    oyentes.forEach((f) => f())
  }
}

export function suscribir(f) {
  oyentes.add(f)
  return () => oyentes.delete(f)
}

export function instanciaActual() {
  return actual
}
