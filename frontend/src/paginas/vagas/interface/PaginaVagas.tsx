import { Search } from 'lucide-react'
import { useState } from 'react'

import { useResultados } from '@/compartilhado/dados/useResultados'
import { useVagas } from '@/compartilhado/dados/useVagas'
import { buscarVagas, type Vaga } from '@/compartilhado/dados/vagas'
import { ATALHOS, BarraFiltros, CabecalhoPagina, Carregando, DicaAtalho, GradeCards, useAtalho, type Filtro } from '@/compartilhado/interface'

import { CardVaga } from '@/widgets/card-vaga'

import { ModalBuscarVagas } from './modais/ModalBuscarVagas'
import styles from './PaginaVagas.module.css'

function opcoes(vagas: Vaga[], campo: 'empresa' | 'localizacao' | 'termoBusca') {
  const valores = vagas.map((vaga) => vaga[campo]).filter((valor): valor is string => Boolean(valor))
  return [...new Set(valores)].sort((a, b) => a.localeCompare(b)).map((valor) => ({ valor, rotulo: valor }))
}

export function PaginaVagas() {
  const { carregando, erro, vagas, recarregar } = useVagas()
  const [buscando, setBuscando] = useState(false)
  const [valores, setValores] = useState<Record<string, string>>({})
  const resultado = useResultados(vagas, valores, buscarVagas)

  const filtros: Filtro[] = [
    { nome: 'empresa', rotulo: 'Todas as empresas', opcoes: opcoes(vagas, 'empresa') },
    { nome: 'localizacao', rotulo: 'Todos os locais', opcoes: opcoes(vagas, 'localizacao') },
    { nome: 'termoBusca', rotulo: 'Todas as buscas', opcoes: opcoes(vagas, 'termoBusca') },
    { nome: 'ordem', rotulo: 'Mais recentes', opcoes: [{ valor: 'ANTIGAS', rotulo: 'Mais antigas' }] },
  ]

  const teclasAtalho = useAtalho(ATALHOS.acaoPrincipal, () => setBuscando(true))

  let conteudo
  if (carregando) {
    conteudo = (
      <div className={styles.caixa}>
        <Carregando texto="Carregando vagas…" />
      </div>
    )
  } else if (erro || resultado.falhou) {
    conteudo = <p className={`${styles.avisoErro} ${styles.caixa}`}>Não foi possível carregar as vagas. Tente de novo.</p>
  } else if (vagas.length === 0) {
    conteudo = <p className={`${styles.aviso} ${styles.caixa}`}>Nenhuma vaga salva ainda. Use “Buscar vagas” para procurar.</p>
  } else if (resultado.itens.length === 0) {
    conteudo = <p className={`${styles.aviso} ${styles.caixa}`}>Nenhuma vaga com esses filtros.</p>
  } else {
    conteudo = (
      <GradeCards unidaAoTopo>
        {resultado.itens.map((vaga) => (
          <li key={vaga.jobId}>
            <CardVaga vaga={vaga} />
          </li>
        ))}
      </GradeCards>
    )
  }

  return (
    <section className={styles.root}>
      <CabecalhoPagina
        titulo="Vagas"
        subtitulo={
          !carregando &&
          !erro &&
          (resultado.filtrando ? `${resultado.itens.length} de ${vagas.length} vagas` : `${vagas.length} vagas salvas`)
        }
        acao={
          <button type="button" className={styles.botaoBuscar} onClick={() => setBuscando(true)} aria-keyshortcuts={teclasAtalho}>
            <Search size={16} aria-hidden="true" />
            Buscar vagas
            <DicaAtalho atalho={ATALHOS.acaoPrincipal} />
          </button>
        }
      >
        <BarraFiltros dica="Pesquisar cargo, empresa, local..." filtros={filtros} valores={valores} onMudar={setValores} />
      </CabecalhoPagina>
      {conteudo}
      <ModalBuscarVagas aberto={buscando} onFechar={() => setBuscando(false)} onBuscou={recarregar} />
    </section>
  )
}
