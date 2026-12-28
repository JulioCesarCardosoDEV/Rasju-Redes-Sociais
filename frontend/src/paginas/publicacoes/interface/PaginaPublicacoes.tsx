import { Plus } from 'lucide-react'
import { useState } from 'react'

import type { Publicacao } from '@/compartilhado/dados/publicacoes'
import { usePublicacoes } from '@/compartilhado/dados/usePublicacoes'
import { Carregando } from '@/compartilhado/interface'

import { CardPublicacao } from './CardPublicacao'
import { NovaPublicacaoModal } from './NovaPublicacaoModal'
import styles from './PaginaPublicacoes.module.css'

interface SecaoPublicacoesProps {
  titulo: string
  descricao?: string
  publicacoes: Publicacao[]
  onRemovida: () => void
}

function SecaoPublicacoes({ titulo, descricao, publicacoes, onRemovida }: SecaoPublicacoesProps) {
  if (publicacoes.length === 0) return null

  return (
    <section className={styles.secao} aria-label={titulo}>
      <h2 className={styles.rotuloSecao}>
        {titulo} · {publicacoes.length}
      </h2>
      {descricao && <p className={styles.aviso}>{descricao}</p>}
      <ul className={styles.lista}>
        {publicacoes.map((publicacao) => (
          <li key={publicacao.id}>
            <CardPublicacao publicacao={publicacao} onRemovida={onRemovida} />
          </li>
        ))}
      </ul>
    </section>
  )
}

export function PaginaPublicacoes() {
  const { carregando, erro, publicacoes, recarregar } = usePublicacoes()
  const [cadastrando, setCadastrando] = useState(false)

  let conteudo
  if (carregando) {
    conteudo = <Carregando texto="Carregando publicações…" />
  } else if (erro) {
    conteudo = <p className={styles.avisoErro}>Não foi possível carregar as publicações. Tente de novo.</p>
  } else if (publicacoes.length === 0) {
    conteudo = <p className={styles.aviso}>Nenhuma publicação encontrada.</p>
  } else {
    conteudo = (
      <>
        <SecaoPublicacoes
          titulo="Suas publicações"
          publicacoes={publicacoes.filter((p) => p.tipo === 'PROPRIA')}
          onRemovida={recarregar}
        />
        <SecaoPublicacoes
          titulo="Compartilhadas por você"
          descricao="Os números são da publicação original."
          publicacoes={publicacoes.filter((p) => p.tipo === 'COMPARTILHADA')}
          onRemovida={recarregar}
        />
      </>
    )
  }

  return (
    <section className={styles.root}>
      <div className={styles.cabecalho}>
        <h1 className={styles.title}>Publicações</h1>
        <button type="button" className={styles.botaoNova} onClick={() => setCadastrando(true)}>
          <Plus size={16} aria-hidden="true" />
          Nova publicação
        </button>
      </div>
      {conteudo}
      {cadastrando && (
        <NovaPublicacaoModal onFechar={() => setCadastrando(false)} onCadastrada={recarregar} />
      )}
    </section>
  )
}
