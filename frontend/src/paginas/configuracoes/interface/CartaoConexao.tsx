import type { ComponentType } from 'react'
import { Unlink } from 'lucide-react'

import styles from './CartaoConexao.module.css'

interface CartaoConexaoProps {
  icon: ComponentType<{ size?: number; className?: string }>
  nome: string
  detalhes: { rotulo: string; valor: string }[]
  onDesconectar?: () => void
}

/** Uma rede conectada: ícone, status e os dados da conta, com ação de desconectar. */
export function CartaoConexao({ icon: Icone, nome, detalhes, onDesconectar }: CartaoConexaoProps) {
  return (
    <article className={styles.root}>
      <div className={styles.icone}>
        <Icone size={22} />
      </div>

      <div className={styles.corpo}>
        <div className={styles.cabecalho}>
          <h3 className={styles.nome}>{nome}</h3>
          <span className={styles.status}>
            <span className={styles.statusDot} aria-hidden="true" />
            Conectado
          </span>
        </div>

        <dl className={styles.detalhes}>
          {detalhes.map((detalhe) => (
            <div key={detalhe.rotulo} className={styles.detalhe}>
              <dt>{detalhe.rotulo}</dt>
              <dd>{detalhe.valor}</dd>
            </div>
          ))}
        </dl>
      </div>

      <button type="button" className={styles.botao} onClick={onDesconectar}>
        <Unlink size={14} />
        Desconectar
      </button>
    </article>
  )
}
