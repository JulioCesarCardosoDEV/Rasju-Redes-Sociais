import { useEffect, useState } from 'react'

const ESPERA_DIGITACAO_MS = 250

/**
 * Aplica busca e filtros no servidor. Sem filtro preenchido, devolve a lista completa.
 * Enquanto a resposta não chega, mantém o resultado anterior para a tela não piscar.
 * A consulta se repete quando `completa` muda, por exemplo depois de cadastrar ou remover.
 */
export function useResultados<T>(
  completa: T[],
  valores: Record<string, string>,
  buscar: (filtros: string, sinal: AbortSignal) => Promise<T[]>,
) {
  const filtros = new URLSearchParams(Object.entries(valores).filter(([, valor]) => valor.trim())).toString()
  const [resposta, setResposta] = useState<{ itens: T[]; falhou: boolean } | null>(null)

  useEffect(() => {
    if (!filtros) return
    const controle = new AbortController()
    const espera = setTimeout(() => {
      buscar(filtros, controle.signal)
        .then((itens) => setResposta({ itens, falhou: false }))
        .catch(() => {
          if (!controle.signal.aborted) setResposta({ itens: [], falhou: true })
        })
    }, ESPERA_DIGITACAO_MS)

    return () => {
      clearTimeout(espera)
      controle.abort()
    }
  }, [filtros, completa, buscar])

  const filtrando = filtros !== ''
  return {
    filtrando,
    itens: filtrando ? (resposta?.itens ?? completa) : completa,
    falhou: filtrando && resposta?.falhou === true,
  }
}
