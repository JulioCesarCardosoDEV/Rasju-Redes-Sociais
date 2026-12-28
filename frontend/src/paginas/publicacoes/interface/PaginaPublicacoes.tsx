import type { Publicacao } from '@/compartilhado/dados/publicacoes'
import { usePublicacoes } from '@/compartilhado/dados/usePublicacoes'
import { Carregando } from '@/compartilhado/interface'

import { CardPublicacao } from './CardPublicacao'
import styles from './PaginaPublicacoes.module.css'

interface SecaoPublicacoesProps {
  titulo: string
  descricao?: string
  publicacoes: Publicacao[]
}

function SecaoPublicacoes({ titulo, descricao, publicacoes }: SecaoPublicacoesProps) {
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
            <CardPublicacao publicacao={publicacao} />
          </li>
        ))}
      </ul>
    </section>
  )
}

export function PaginaPublicacoes() {
  const { carregando, erro, publicacoes } = usePublicacoes()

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
        />
        <SecaoPublicacoes
          titulo="Compartilhadas por você"
          descricao="Os números são da publicação original."
          publicacoes={publicacoes.filter((p) => p.tipo === 'COMPARTILHADA')}
        />
      </>
    )
  }

  return (
    <section className={styles.root}>
      <h1 className={styles.title}>Publicações</h1>
      {conteudo}
    </section>
  )
}
