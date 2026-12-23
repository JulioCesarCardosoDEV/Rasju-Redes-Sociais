import { IconeLinkedin } from '@/compartilhado/interface'

import { contaLinkedin } from '../modelo/conexoes'
import { CartaoConexao } from './CartaoConexao'
import styles from './PaginaConfiguracoes.module.css'

export function PaginaConfiguracoes() {
  return (
    <section className={styles.root}>
      <h1 className={styles.title}>Configurações</h1>

      <section className={styles.secao} aria-labelledby="configuracoes-conexoes">
        <h2 id="configuracoes-conexoes" className={styles.rotuloSecao}>
          Conexões
        </h2>
        <ul className={styles.lista}>
          <li>
            <CartaoConexao
              icon={IconeLinkedin}
              nome={contaLinkedin.nome}
              detalhes={[
                { rotulo: 'Conta', valor: contaLinkedin.conta },
                { rotulo: 'E-mail', valor: contaLinkedin.email },
                { rotulo: 'Conectada em', valor: contaLinkedin.conectadaEm },
              ]}
            />
          </li>
        </ul>
      </section>
    </section>
  )
}
