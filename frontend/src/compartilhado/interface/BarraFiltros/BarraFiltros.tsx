import { Search } from 'lucide-react'
import { useRef } from 'react'

import { ATALHOS } from '../Atalho/atalhos'
import { DicaAtalho } from '../Atalho/DicaAtalho'
import { useAtalho } from '../Atalho/useAtalho'
import styles from './BarraFiltros.module.css'

export interface OpcaoFiltro {
  valor: string
  rotulo: string
}

export interface Filtro {
  nome: string
  rotulo: string
  opcoes: OpcaoFiltro[]
}

interface BarraFiltrosProps {
  dica: string
  filtros: Filtro[]
  valores: Record<string, string>
  onMudar: (valores: Record<string, string>) => void
}

/** Campo de busca e listas de filtro. O texto digitado fica em `valores.busca`. */
export function BarraFiltros({ dica, filtros, valores, onMudar }: BarraFiltrosProps) {
  const mudar = (nome: string, valor: string) => onMudar({ ...valores, [nome]: valor })
  const algumPreenchido = Object.values(valores).some(Boolean)
  const campo = useRef<HTMLInputElement>(null)
  const teclasAtalho = useAtalho(ATALHOS.pesquisar, () => campo.current?.focus())

  return (
    <div className={styles.root} role="search">
      <label className={styles.busca}>
        <Search size={16} aria-hidden="true" />
        <input
          ref={campo}
          aria-keyshortcuts={teclasAtalho}
          type="search"
          value={valores.busca ?? ''}
          onChange={(evento) => mudar('busca', evento.target.value)}
          placeholder={dica}
          aria-label={dica}
        />
        <DicaAtalho atalho={ATALHOS.pesquisar} />
      </label>

      {filtros.map((filtro) => (
        <select
          key={filtro.nome}
          className={styles.filtro}
          value={valores[filtro.nome] ?? ''}
          onChange={(evento) => mudar(filtro.nome, evento.target.value)}
          aria-label={filtro.rotulo}
        >
          <option value="">{filtro.rotulo}</option>
          {filtro.opcoes.map((opcao) => (
            <option key={opcao.valor} value={opcao.valor}>
              {opcao.rotulo}
            </option>
          ))}
        </select>
      ))}

      {algumPreenchido && (
        <button type="button" className={styles.limpar} onClick={() => onMudar({})}>
          Limpar filtros
        </button>
      )}
    </div>
  )
}
