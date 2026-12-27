import type { ReactNode } from 'react'
import { Link } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { iniciaisDoNome } from '@/compartilhado/dados/iniciais'
import type { ContaLinkedin, PerfilLinkedin } from '@/compartilhado/dados/conexoes'
import { useContaLinkedin } from '@/compartilhado/dados/useContaLinkedin'
import { usePerfilLinkedin } from '@/compartilhado/dados/usePerfilLinkedin'
import { Avatar } from '@/compartilhado/interface'

import styles from './PaginaPerfil.module.css'

/** "2024-08-01" -> "ago. de 2024" */
function formatarMes(data: string | null): string | null {
  if (!data) return null
  return new Date(`${data}T00:00:00`).toLocaleDateString('pt-BR', { month: 'short', year: 'numeric' })
}

function formatarPeriodo(inicio: string | null, fim: string | null, atual = false): string | null {
  const ini = formatarMes(inicio)
  const fimTexto = atual ? 'Atual' : formatarMes(fim)
  if (!ini && !fimTexto) return null
  if (!ini) return fimTexto
  if (!fimTexto) return ini
  return `${ini} – ${fimTexto}`
}

/** Junta os textos preenchidos com " · " */
function juntar(...partes: (string | null | undefined)[]): string {
  return partes.filter((p): p is string => Boolean(p && p.trim())).join(' · ')
}

interface CardSecaoProps {
  titulo: string
  children: ReactNode
}

/** Cartão de uma seção do perfil */
function CardSecao({ titulo, children }: CardSecaoProps) {
  return (
    <section className={styles.cardSecao} aria-label={titulo}>
      <h2 className={styles.rotuloSecao}>{titulo}</h2>
      {children}
    </section>
  )
}

interface ItemProps {
  titulo: string
  subtitulo?: string
  detalhe?: string | null
  link?: string | null
}

/** Um item dentro de um cartão */
function Item({ titulo, subtitulo, detalhe, link }: ItemProps) {
  return (
    <li className={styles.item}>
      <span className={styles.itemTitulo}>{titulo}</span>
      {subtitulo && <span className={styles.itemSub}>{subtitulo}</span>}
      {detalhe && <span className={styles.itemDetalhe}>{detalhe}</span>}
      {link && (
        <a href={link} target="_blank" rel="noreferrer" className={styles.itemLink}>
          Ver certificado
        </a>
      )}
    </li>
  )
}

function ConteudoPerfil({ perfil, conta }: { perfil: PerfilLinkedin; conta: ContaLinkedin }) {
  const { experiencias, formacoes, certificacoes, habilidades, idiomas, projetos } = perfil

  return (
    <>
      <article className={styles.cabecalho}>
        <Avatar
          initials={iniciaisDoNome(conta.nome)}
          variant="user"
          imagemUrl={conta.urlFoto}
          tamanho="grande"
        />
        <div className={styles.identidade}>
          <h2 className={styles.nome}>{conta.nome}</h2>
          {perfil.titulo && <p className={styles.titulo}>{perfil.titulo}</p>}
          <p className={styles.meta}>
            {juntar(perfil.local, conta.email)}
          </p>
          <span className={styles.status}>
            <span className={styles.statusDot} aria-hidden="true" />
            Conectado ao LinkedIn desde {new Date(conta.conectadaEm).toLocaleDateString('pt-BR')}
          </span>
        </div>
      </article>

      <div className={styles.grade}>
        {experiencias.length > 0 && (
          <CardSecao titulo="Experiência">
            <ul className={styles.lista}>
              {experiencias.map((e, i) => (
                <Item
                  key={i}
                  titulo={e.cargo}
                  subtitulo={juntar(e.empresa, e.modalidade, e.local)}
                  detalhe={formatarPeriodo(e.inicio, e.fim, e.atual)}
                />
              ))}
            </ul>
          </CardSecao>
        )}

        {formacoes.length > 0 && (
          <CardSecao titulo="Formação">
            <ul className={styles.lista}>
              {formacoes.map((f, i) => (
                <Item
                  key={i}
                  titulo={f.instituicao}
                  subtitulo={juntar(f.curso, f.grau)}
                  detalhe={formatarPeriodo(f.inicio, f.fim)}
                />
              ))}
            </ul>
          </CardSecao>
        )}

        {certificacoes.length > 0 && (
          <CardSecao titulo="Certificações">
            <ul className={styles.lista}>
              {certificacoes.map((c, i) => (
                <Item
                  key={i}
                  titulo={c.nome}
                  subtitulo={c.emissor ?? undefined}
                  detalhe={formatarMes(c.emitidaEm)}
                  link={c.url}
                />
              ))}
            </ul>
          </CardSecao>
        )}

        {idiomas.length > 0 && (
          <CardSecao titulo="Idiomas">
            <ul className={styles.lista}>
              {idiomas.map((i) => (
                <Item key={i.idioma} titulo={i.idioma} subtitulo={i.nivel ?? undefined} />
              ))}
            </ul>
          </CardSecao>
        )}

        {projetos.length > 0 && (
          <CardSecao titulo="Projetos">
            <ul className={styles.lista}>
              {projetos.map((p, i) => (
                <Item
                  key={i}
                  titulo={p.nome}
                  subtitulo={p.descricao ?? undefined}
                  detalhe={formatarPeriodo(p.inicio, p.fim)}
                />
              ))}
            </ul>
          </CardSecao>
        )}

        {habilidades.length > 0 && (
          <div className={styles.larguraTotal}>
            <CardSecao titulo={`Habilidades · ${habilidades.length}`}>
              <ul className={styles.chips}>
                {habilidades.map((h) => (
                  <li key={h} className={styles.chip}>
                    {h}
                  </li>
                ))}
              </ul>
            </CardSecao>
          </div>
        )}
      </div>
    </>
  )
}

export function PaginaPerfil() {
  const contaEstado = useContaLinkedin()
  const perfilEstado = usePerfilLinkedin()
  const carregando = contaEstado.carregando || perfilEstado.carregando
  const erro = contaEstado.erro || perfilEstado.erro

  let conteudo
  if (carregando) {
    conteudo = <p className={styles.aviso}>Carregando perfil…</p>
  } else if (erro) {
    conteudo = <p className={styles.avisoErro}>Não foi possível carregar o perfil. Tente de novo.</p>
  } else if (!contaEstado.conta || !perfilEstado.perfil) {
    conteudo = (
      <div className={styles.vazio}>
        <p className={styles.aviso}>Nenhuma conta do LinkedIn conectada.</p>
        <Link to={ROTAS.configuracoes} className={styles.acao}>
          Conectar em Configurações
        </Link>
      </div>
    )
  } else {
    conteudo = <ConteudoPerfil perfil={perfilEstado.perfil} conta={contaEstado.conta} />
  }

  return (
    <section className={styles.root}>
      <h1 className={styles.title}>Perfil</h1>
      {conteudo}
    </section>
  )
}
