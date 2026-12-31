import { ExternalLink, MapPin } from 'lucide-react'
import { Link } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { iniciaisDaEmpresa } from '@/compartilhado/dados/iniciaisEmpresa'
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


export function CardVaga({ vaga }: CardVagaProps) {
  const publicadaEm = formatarData(vaga.publicadaEm)

  return (
    <article className={styles.root}>
      <div className={styles.corpo}>
        <div className={styles.empresaLinha}>
          <Avatar initials={iniciaisDaEmpresa(vaga.empresa)} variant="workspace" imagemUrl={vaga.urlLogo} />
          <p className={styles.empresa}>
            <Link to={`${ROTAS.empresas}/${encodeURIComponent(vaga.empresa)}`} className={styles.linkEmpresa}>
              {vaga.empresa}
            </Link>
          </p>
        </div>

        <h3 className={styles.titulo}>
          <Link to={`${ROTAS.vagas}/${vaga.jobId}`} className={styles.linkCard} title={vaga.titulo}>
            {vaga.titulo}
          </Link>
        </h3>

        {vaga.localizacao && (
          <span className={styles.local}>
            <MapPin size={14} aria-hidden="true" />
            {vaga.localizacao}
          </span>
        )}

        <span className={styles.busca}>Busca: {vaga.termoBusca}</span>

        <div className={styles.rodape}>
          <span className={styles.origem}>
            <IconeLinkedin size={14} />
            <span className={styles.textoOculto}>LinkedIn</span>
            {publicadaEm}
          </span>

          {vaga.link && (
            <a className={styles.link} href={vaga.link} target="_blank" rel="noopener noreferrer">
              <ExternalLink size={14} aria-hidden="true" />
              Ver vaga
            </a>
          )}
        </div>
      </div>
    </article>
  )
}
