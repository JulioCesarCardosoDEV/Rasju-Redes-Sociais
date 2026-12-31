import { ArrowLeft, ExternalLink } from 'lucide-react'
import { Link, useParams } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { iniciaisDaEmpresa } from '@/compartilhado/dados/iniciaisEmpresa'
import { useEmpresas } from '@/compartilhado/dados/useEmpresas'
import { useVagas } from '@/compartilhado/dados/useVagas'
import { Avatar, Carregando, GradeCards } from '@/compartilhado/interface'
import { CardVaga } from '@/widgets/card-vaga'

import styles from './PaginaEmpresas.module.css'

export function PaginaDetalheEmpresa() {
  const { nome = '' } = useParams()
  const { empresas } = useEmpresas()
  const { carregando, erro, vagas } = useVagas()
  const empresa = empresas.find((item) => item.nome === nome)
  const daEmpresa = vagas.filter((vaga) => vaga.empresa === nome)

  let conteudo
  if (carregando) {
    conteudo = (
      <div className={styles.caixa}>
        <Carregando texto="Carregando vagas…" />
      </div>
    )
  } else if (erro) {
    conteudo = <p className={styles.caixa}>Não foi possível carregar as vagas. Tente de novo.</p>
  } else if (daEmpresa.length === 0) {
    conteudo = <p className={styles.caixa}>Nenhuma vaga salva dessa empresa.</p>
  } else {
    conteudo = (
      <GradeCards>
        {daEmpresa.map((vaga) => (
          <li key={vaga.jobId}>
            <CardVaga vaga={vaga} />
          </li>
        ))}
      </GradeCards>
    )
  }

  return (
    <section className={styles.root}>
      <Link className={styles.voltar} to={ROTAS.empresas}>
        <ArrowLeft size={16} aria-hidden="true" />
        Empresas
      </Link>

      <header className={styles.perfil}>
        <Avatar initials={iniciaisDaEmpresa(nome)} variant="workspace" imagemUrl={empresa?.urlLogo} />
        <div>
          <h1 className={styles.titulo}>{nome}</h1>
          <p className={styles.total}>{empresa?.setores ?? 'Abra uma vaga para carregar logo e setor.'}</p>
        </div>
        {empresa?.urlEmpresa?.startsWith('https://') && (
          <a className={styles.site} href={empresa.urlEmpresa} target="_blank" rel="noopener noreferrer">
            <ExternalLink size={14} aria-hidden="true" />
            Ver no LinkedIn
          </a>
        )}
      </header>

      {conteudo}
    </section>
  )
}
