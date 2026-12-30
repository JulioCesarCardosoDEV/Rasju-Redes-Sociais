import { useEffect, useEffectEvent } from 'react'

export function useAtalhoAlt(letra: string, acao: () => void) {
  const executar = useEffectEvent(acao)

  useEffect(() => {
    function aoPressionar(evento: KeyboardEvent) {
      const combinacao = evento.altKey && !evento.ctrlKey && !evento.metaKey && !evento.shiftKey
      if (!combinacao || evento.repeat || evento.code !== `Key${letra.toUpperCase()}`) return
      if (document.querySelector('dialog[open]')) return

      evento.preventDefault()
      executar()
    }

    window.addEventListener('keydown', aoPressionar)
    return () => window.removeEventListener('keydown', aoPressionar)
  }, [letra])
}
