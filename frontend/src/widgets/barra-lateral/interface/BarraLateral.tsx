import { CircleHelp, ExternalLink, Plus, Settings } from 'lucide-react'

import { URL_CENTRAL_AJUDA, ROTAS } from '@/compartilhado/configuracao'
import { Logo } from '@/compartilhado/interface'

import { usuarioAtual, espacoAtual } from '../modelo/dadosSimulados'
import { navegacaoPrincipal, redes } from '../modelo/navegacao'
import { CartaoAjuda } from './CartaoAjuda'
import styles from './BarraLateral.module.css'
import { ItemBarraLateral } from './ItemBarraLateral'
import { MenuUsuario } from './MenuUsuario'
import { TrocadorEspaco } from './TrocadorEspaco'

export function BarraLateral() {
  return (
    <aside className={styles.sidebar}>
      <div className={styles.logo}>
        <Logo />
      </div>

      <TrocadorEspaco {...espacoAtual} />

      <nav className={styles.section} aria-labelledby="barra-lateral-principal">
        <h2 id="barra-lateral-principal" className={styles.sectionLabel}>
          Principal
        </h2>
        <ul className={styles.list}>
          {navegacaoPrincipal.map((item) => (
            <li key={item.to}>
              <ItemBarraLateral {...item} />
            </li>
          ))}
        </ul>
      </nav>

      <section className={styles.section} aria-labelledby="barra-lateral-redes">
        <div className={styles.sectionHeader}>
          <h2 id="barra-lateral-redes" className={styles.sectionLabel}>
            Suas redes
          </h2>
          <button type="button" className={styles.addButton} aria-label="Adicionar rede">
            <Plus size={18} />
          </button>
        </div>
        <ul className={styles.list}>
          {redes.map((network) => (
            <li key={network.id}>
              <ItemBarraLateral
                icon={network.icon}
                label={network.label}
                trailing={
                  network.connected && <span className={styles.statusDot} title="Conectado" />
                }
              />
            </li>
          ))}
        </ul>
      </section>

      <div className={styles.footer}>
        <div className={styles.helpCard}>
          <CartaoAjuda />
        </div>
        <ul className={styles.list}>
          <li>
            <ItemBarraLateral icon={Settings} label="Configurações" to={ROTAS.configuracoes} />
          </li>
          <li>
            <ItemBarraLateral
              icon={CircleHelp}
              label="Central de ajuda"
              href={URL_CENTRAL_AJUDA}
              trailing={<ExternalLink size={16} />}
            />
          </li>
        </ul>
        <div className={styles.divider} />
        <MenuUsuario {...usuarioAtual} />
      </div>
    </aside>
  )
}
