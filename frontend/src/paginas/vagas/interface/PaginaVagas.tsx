import { Search } from 'lucide-react'
import { useState } from 'react'

import { useVagas } from '@/compartilhado/dados/useVagas'
import { Carregando } from '@/compartilhado/interface'

import { CardVaga } from './CardVaga'
import { ModalBuscarVagas } from './modais/ModalBuscarVagas'
import styles from './PaginaVagas.module.css'

export function PaginaVagas() {
  const { carregando, erro, vagas, recarregar } = useVagas()
  const [buscando, setBuscando] = useState(false)

  let conteudo
  if (carregando) {
    conteudo = <Carregando texto="Carregando vagas…" />
  } else if (erro) {
    conteudo = <p className={styles.avisoErro}>Não foi possível carregar as vagas. Tente de novo.</p>
  } else if (vagas.length === 0) {
    conteudo = <p className={styles.aviso}>Nenhuma vaga salva ainda. Use “Buscar vagas” para procurar.</p>
  } else {
    conteudo = (
      <ul className={styles.lista}>
        {vagas.map((vaga) => (
          <li key={vaga.jobId}>
            <CardVaga vaga={vaga} />
          </li>
        ))}
      </ul>
    )
  }

  return (
    <section className={styles.root}>
      <div className={styles.cabecalho}>
        <div className={styles.textos}>
          <h1 className={styles.title}>Vagas</h1>
          {!carregando && !erro && <p className={styles.aviso}>{vagas.length} vagas salvas</p>}
        </div>
        <button type="button" className={styles.botaoBuscar} onClick={() => setBuscando(true)}>
          <Search size={16} aria-hidden="true" />
          Buscar vagas
        </button>
      </div>
      {conteudo}
      <ModalBuscarVagas aberto={buscando} onFechar={() => setBuscando(false)} onBuscou={recarregar} />
    </section>
  )
}
