const fmt = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

export function fecha(iso) {
  return iso ? fmt.format(new Date(iso)) : ''
}
