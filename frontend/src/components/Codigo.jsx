import { useMemo } from 'react'
import hljs from 'highlight.js/lib/common'

export default function Codigo({ codigo, lenguaje }) {
  const html = useMemo(() => {
    if (lenguaje && hljs.getLanguage(lenguaje)) {
      return hljs.highlight(codigo, { language: lenguaje }).value
    }
    return hljs.highlightAuto(codigo).value
  }, [codigo, lenguaje])
  return (
    <pre className="codigo">
      <code className="hljs" dangerouslySetInnerHTML={{ __html: html }} />
    </pre>
  )
}
