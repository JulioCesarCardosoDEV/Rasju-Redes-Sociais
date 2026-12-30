import { ArrowLeft, ExternalLink, MapPin } from 'lucide-react'
import { useState } from 'react'
import { Link, useParams } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { useDetalheVaga } from '@/compartilhado/dados/useDetalheVaga'
import type { DetalheVaga, Vaga } from '@/compartilhado/dados/vagas'
import { Carregando } from '@/compartilhado/interface'

import { formatarDescricao } from './formatarDescricao'
import styles from './PaginaDetalheVaga.module.css'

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

function LogoEmpresa({ empresa, url }: { empresa: string; url: string | null }) {
  const [falhou, setFalhou] = useState(false)

  if (!url || falhou) {
    return <span className={styles.logoIniciais}>{iniciaisDaEmpresa(empresa)}</span>
  }
  return (
    <img
      className={styles.logo}
      src={url}
      alt={`Logo de ${empresa}`}
      referrerPolicy="no-referrer"
      onError={() => setFalhou(true)}
    />
  )
}

function Informacao({ rotulo, valor }: { rotulo: string; valor: string | null }) {
  return (
    <div className={styles.informacao}>
      <dt>{rotulo}</dt>
      <dd>{valor ?? 'Não informado'}</dd>
    </div>
  )
}

function DescricaoVaga({ texto }: { texto: string }) {
  const secoes = formatarDescricao(texto)

  return (
    <div className={styles.secoes}>
      {secoes.map((secao, indiceSecao) => (
        <div key={indiceSecao} className={styles.bloco}>
          {secao.titulo && <h3 className={styles.subtitulo}>{secao.titulo}</h3>}
          {secao.blocos.map((bloco, indiceBloco) =>
            bloco.tipo === 'lista' ? (
              <ul key={indiceBloco} className={styles.lista}>
                {bloco.itens.map((item, indiceItem) => (
                  <li key={indiceItem}>{item}</li>
                ))}
              </ul>
            ) : (
              <p key={indiceBloco} className={styles.paragrafo}>{bloco.texto}</p>
            ),
          )}
        </div>
      ))}
    </div>
  )
}

function ConteudoVaga({ vaga, detalhe }: { vaga: Vaga; detalhe: DetalheVaga | null }) {
  const publicadaEm = formatarData(vaga.publicadaEm)

  return (
    <div className={styles.layout}>
      <article className={styles.principal}>
        <header className={styles.cabecalho}>
          <div className={styles.empresaLinha}>
            <div className={styles.logoBox}>
              <LogoEmpresa empresa={vaga.empresa} url={detalhe?.urlLogo ?? null} />
            </div>
            <p className={styles.empresa}>{vaga.empresa}</p>
          </div>
          <h1 className={styles.titulo}>{vaga.titulo}</h1>
          <span className={styles.meta}>
            {vaga.localizacao && (
              <span>
                <MapPin size={14} aria-hidden="true" /> {vaga.localizacao}
              </span>
            )}
            {publicadaEm && <span>Publicada em {publicadaEm}</span>}
          </span>
        </header>

        <section className={styles.secao} aria-label="Descrição da vaga">
          <h2 className={styles.rotuloSecao}>Sobre a vaga</h2>
          {detalhe?.descricao ? (
            <DescricaoVaga texto={detalhe.descricao} />
          ) : (
            <p className={styles.paragrafo}>Descrição não disponível.</p>
          )}
        </section>
      </article>

      <aside className={styles.lateral} aria-label="Resumo da vaga">
        <div className={styles.cartaoEmpresa}>
          <div className={styles.logoBox}>
            <LogoEmpresa empresa={vaga.empresa} url={detalhe?.urlLogo ?? null} />
          </div>
          <p className={styles.empresaLateral}>{vaga.empresa}</p>
        </div>

        {vaga.link && (
          <a className={styles.botaoVaga} href={vaga.link} target="_blank" rel="noopener noreferrer">
            <ExternalLink size={16} aria-hidden="true" />
            Ver vaga no LinkedIn
          </a>
        )}

        <dl className={styles.informacoes}>
          <Informacao rotulo="Senioridade" valor={detalhe?.senioridade ?? null} />
          <Informacao rotulo="Tipo de contrato" valor={detalhe?.tipoContrato ?? null} />
          <Informacao rotulo="Setores" valor={detalhe?.setores ?? null} />
          <Informacao rotulo="Candidaturas" valor={detalhe?.candidaturas ?? null} />
          <Informacao rotulo="Salário" valor={detalhe?.salario ?? null} />
          <Informacao rotulo="Site da empresa" valor={detalhe?.urlEmpresa ?? null} />
        </dl>
      </aside>
    </div>
  )
}

export function PaginaDetalheVaga() {
  const { jobId = '' } = useParams()
  const { carregando, erro, vaga } = useDetalheVaga(jobId)

  return (
    <section className={styles.root}>
      <Link to={ROTAS.vagas} className={styles.voltar}>
        <ArrowLeft size={16} aria-hidden="true" />
        Voltar
      </Link>

      {carregando && <Carregando texto="Buscando os detalhes da vaga…" />}
      {!carregando && erro && <p className={styles.avisoErro}>{erro}</p>}
      {!carregando && vaga && <ConteudoVaga vaga={vaga.vaga} detalhe={vaga.detalhe} />}
    </section>
  )
}
