import { ATALHOS, definirAtalhosAtivos, useAtalhosAtivos } from '@/compartilhado/interface'

import styles from './CardAtalhos.module.css'

export function CardAtalhos() {
  const ativos = useAtalhosAtivos()

  return (
    <div className={styles.root}>
      <div className={styles.linha}>
        <div className={styles.textos}>
          <span id="atalhos-titulo" className={styles.titulo}>
            Atalhos de teclado
          </span>
          <span id="atalhos-descricao" className={styles.descricao}>
            Mostra os atalhos nos botões e permite usá-los.
          </span>
        </div>

        <button
          type="button"
          role="switch"
          aria-checked={ativos}
          aria-labelledby="atalhos-titulo"
          aria-describedby="atalhos-descricao"
          className={styles.chave}
          onClick={() => definirAtalhosAtivos(!ativos)}
        />
      </div>

      {ativos && (
        <ul className={styles.lista}>
          {Object.values(ATALHOS).map((atalho) => (
            <li key={atalho.teclas} className={styles.item}>
              <span>{atalho.descricao}</span>
              <kbd className={styles.teclas}>{atalho.teclas}</kbd>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
