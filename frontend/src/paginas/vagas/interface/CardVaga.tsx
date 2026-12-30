import { ExternalLink, MapPin } from 'lucide-react'
import { Link } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import type { Vaga } from '@/compartilhado/dados/vagas'
import { Avatar, IconeLinkedin } from '@/compartilhado/interface'

import styles from './CardVaga.module.css'

interface CardVagaProps {
  vaga: Vaga
}

function formatarData(data: string | null) {
  if (!data) return null
  const [ano, mes, dia] = data.split('-')
  return `${dia}/${mes}/${ano}`
}

function iniciaisDaEmpresa(nome: string) {
  return nome
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((palavra) => palavra[0].toUpperCase())
    .join('')
}

export function CardVaga({ vaga }: CardVagaProps) {
  const publicadaEm = formatarData(vaga.publicadaEm)

  return (
    <article className={styles.root}>
      <div className={styles.capa}>
        <h3 className={styles.tituloCapa}>
          <Link to={`${ROTAS.vagas}/${vaga.jobId}`} className={styles.linkCard}>
            {vaga.titulo}
          </Link>
        </h3>
      </div>

      <div className={styles.corpo}>
        <div className={styles.empresaLinha}>
          <Avatar initials={iniciaisDaEmpresa(vaga.empresa)} variant="workspace" />
          <p className={styles.empresa}>{vaga.empresa}</p>
        </div>

        {vaga.localizacao && (
          <span className={styles.local}>
            <MapPin size={14} aria-hidden="true" />
            {vaga.localizacao}
          </span>
        )}

        <span className={styles.origem}>
          <IconeLinkedin size={14} />
          LinkedIn
          {publicadaEm && ` · publicada em ${publicadaEm}`}
        </span>

        {vaga.link && (
          <a className={styles.link} href={vaga.link} target="_blank" rel="noopener noreferrer">
            <ExternalLink size={14} aria-hidden="true" />
            Ver vaga
          </a>
        )}

        <div className={styles.rodape}>
          <span className={styles.busca}>Busca: {vaga.termoBusca}</span>
        </div>
      </div>
    </article>
  )
}
