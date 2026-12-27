import type { ComponentType } from 'react'
import { Link, Unlink } from 'lucide-react'

import styles from './CardConexao.module.css'

interface CardConexaoProps {
  icon: ComponentType<{ size?: number; className?: string }>
  nome: string
  conectada: boolean
  detalhes?: { rotulo: string; valor: string }[]
  onConectar?: () => void
  onDesconectar?: () => void
}

/**
 * Uma rede social na tela de conexões.
 * Conectada: mostra os dados da conta. Não conectada: o cartão inteiro é um botão para conectar.
 */
export function CardConexao({
  icon: Icone,
  nome,
  conectada,
  detalhes = [],
  onConectar,
  onDesconectar,
}: CardConexaoProps) {
  const conteudo = (
    <>
      <div className={styles.icone}>
        <Icone size={22} />
      </div>

      <div className={styles.corpo}>
        <div className={styles.cabecalho}>
          <span className={styles.nome}>{nome}</span>
          <span className={conectada ? styles.status : styles.statusDesconectado}>
            <span className={conectada ? styles.statusDot : styles.statusDotDesconectado} aria-hidden="true" />
            {conectada ? 'Conectado' : 'Não conectado'}
          </span>
        </div>

        {conectada && (
          <dl className={styles.detalhes}>
            {detalhes.map((detalhe) => (
              <div key={detalhe.rotulo} className={styles.detalhe}>
                <dt>{detalhe.rotulo}</dt>
                <dd>{detalhe.valor}</dd>
              </div>
            ))}
          </dl>
        )}
      </div>

      {!conectada && (
        <span className={styles.acao}>
          <Link size={14} />
          Conectar
        </span>
      )}
    </>
  )

  if (conectada) {
    return (
      <article className={styles.root}>
        {conteudo}
        <button type="button" className={styles.botaoDesconectar} onClick={onDesconectar}>
          <Unlink size={14} />
          Desconectar
        </button>
      </article>
    )
  }

  return (
    <button type="button" className={styles.rootClicavel} onClick={onConectar}>
      {conteudo}
    </button>
  )
}
