import { useCallback, useEffect, useSyncExternalStore } from 'react'

interface Registro {
  dados?: unknown
  falhou: boolean
}

const SEM_REGISTRO: Registro = { falhou: false }
const memoria = new Map<string, Registro>()
const ultimoPedido = new Map<string, number>()
const ouvintes = new Set<() => void>()

function assinar(avisar: () => void) {
  ouvintes.add(avisar)
  return () => {
    ouvintes.delete(avisar)
  }
}

function guardar(chave: string, registro: Registro) {
  memoria.set(chave, registro)
  ouvintes.forEach((avisar) => avisar())
}

function atualizar(chave: string, buscar: () => Promise<unknown>) {
  const pedido = (ultimoPedido.get(chave) ?? 0) + 1
  ultimoPedido.set(chave, pedido)

  buscar()
    .then((dados) => {
      if (ultimoPedido.get(chave) === pedido) guardar(chave, { dados, falhou: false })
    })
    .catch(() => {
      if (ultimoPedido.get(chave) === pedido) guardar(chave, { ...memoria.get(chave), falhou: true })
    })
}

/**
 * Padrão de leitura de dados do projeto: mostra na hora o que está na memória e atualiza por trás.
 * Telas que usam a mesma chave recebem os mesmos dados. A busca se repete quando `revalidarQuando` muda.
 */
export function useConsulta<T>(chave: string, buscar: () => Promise<T>, revalidarQuando?: string) {
  const registro = useSyncExternalStore(assinar, () => memoria.get(chave) ?? SEM_REGISTRO)
  const recarregar = useCallback(() => atualizar(chave, buscar), [chave, buscar])

  useEffect(() => {
    recarregar()
  }, [recarregar, revalidarQuando])

  const dados = registro.dados as T | undefined

  return {
    dados,
    carregando: dados === undefined && !registro.falhou,
    erro: dados === undefined && registro.falhou,
    recarregar,
  }
}
