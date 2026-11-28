const fmt = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

// El backend guarda las fechas en UTC y las envía sin zona ("2026-11-28T19:32:00").
// Sin la Z el navegador las tomaría como hora local y saldrían 5 horas adelantadas en Lima.
const TIENE_ZONA = /(Z|[+-]\d{2}:?\d{2})$/

export function fecha(iso) {
  if (!iso) return ''
  return fmt.format(new Date(TIENE_ZONA.test(iso) ? iso : iso + 'Z'))
}
