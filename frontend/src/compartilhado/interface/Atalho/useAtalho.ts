import { useEffect, useEffectEvent } from 'react'

import type { Atalho } from './atalhos'
import { useAtalhosAtivos } from './preferenciaAtalhos'

export function useAtalho({ letra, teclas }: Atalho, acao: () => void) {
  const ativos = useAtalhosAtivos()
  const executar = useEffectEvent(acao)

  useEffect(() => {
    if (!ativos) return

    function aoPressionar(evento: KeyboardEvent) {
      const combinacao = evento.altKey && !evento.ctrlKey && !evento.metaKey && !evento.shiftKey
      if (!combinacao || evento.repeat || evento.code !== `Key${letra.toUpperCase()}`) return
      if (document.querySelector('dialog[open]')) return

      evento.preventDefault()
      executar()
    }

    window.addEventListener('keydown', aoPressionar)
    return () => window.removeEventListener('keydown', aoPressionar)
  }, [ativos, letra])

  return ativos ? teclas.replaceAll(' ', '') : undefined
}
