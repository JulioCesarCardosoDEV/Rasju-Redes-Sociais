import { useState } from 'react'
import { Link } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { iniciaisDaEmpresa } from '@/compartilhado/dados/iniciaisEmpresa'
import { useEmpresas } from '@/compartilhado/dados/useEmpresas'
import { Avatar, BarraFiltros, CabecalhoPagina, Carregando, GradeCards } from '@/compartilhado/interface'

import styles from './PaginaEmpresas.module.css'

const semAcento = (texto: string) => texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()

export function PaginaEmpresas() {
  const { carregando, erro, empresas } = useEmpresas()
  const [valores, setValores] = useState<Record<string, string>>({})
  const busca = semAcento(valores.busca?.trim() ?? '')
  const visiveis = empresas.filter((empresa) => semAcento(empresa.nome).includes(busca))

  let conteudo
  if (carregando) {
    conteudo = (
      <div className={styles.caixa}>
        <Carregando texto="Carregando empresas…" />
      </div>
    )
  } else if (erro) {
    conteudo = <p className={styles.caixa}>Não foi possível carregar as empresas. Tente de novo.</p>
  } else if (visiveis.length === 0) {
    conteudo = (
      <p className={styles.caixa}>
        {busca ? 'Nenhuma empresa com esse nome.' : 'Nenhuma empresa ainda. Elas aparecem quando você busca vagas.'}
      </p>
    )
  } else {
    conteudo = (
      <GradeCards unidaAoTopo>
        {visiveis.map((empresa) => (
          <li key={empresa.nome}>
            <Link className={styles.card} to={`${ROTAS.empresas}/${encodeURIComponent(empresa.nome)}`}>
              <Avatar initials={iniciaisDaEmpresa(empresa.nome)} variant="workspace" imagemUrl={empresa.urlLogo} />
              <span className={styles.nome}>{empresa.nome}</span>
              <span className={styles.total}>
                {empresa.vagas} {empresa.vagas === 1 ? 'vaga salva' : 'vagas salvas'}
              </span>
            </Link>
          </li>
        ))}
      </GradeCards>
    )
  }

  return (
    <section className={styles.root}>
      <CabecalhoPagina titulo="Empresas" subtitulo={!carregando && !erro && `${empresas.length} empresas`}>
        <BarraFiltros dica="Pesquisar empresa..." filtros={[]} valores={valores} onMudar={setValores} />
      </CabecalhoPagina>
      {conteudo}
    </section>
  )
}
