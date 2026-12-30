import { useSyncExternalStore } from 'react'

const CHAVE = 'rasju.atalhos'
const ouvintes = new Set<() => void>()

function assinar(ouvinte: () => void) {
  ouvintes.add(ouvinte)
  window.addEventListener('storage', ouvinte)
  return () => {
    ouvintes.delete(ouvinte)
    window.removeEventListener('storage', ouvinte)
  }
}

function lerAtivos() {
  return localStorage.getItem(CHAVE) !== 'desativados'
}

export function definirAtalhosAtivos(ativos: boolean) {
  localStorage.setItem(CHAVE, ativos ? 'ativados' : 'desativados')
  ouvintes.forEach((ouvinte) => ouvinte())
}

export function useAtalhosAtivos() {
  return useSyncExternalStore(assinar, lerAtivos)
}
