import { ChevronLeft, ChevronRight, CircleHelp, ExternalLink, Settings } from 'lucide-react'
import { useState } from 'react'
import { useLocation } from 'react-router'

import { URL_CENTRAL_AJUDA, ROTAS } from '@/compartilhado/configuracao'
import { iniciaisDoNome } from '@/compartilhado/dados/iniciais'
import { useContaLinkedin } from '@/compartilhado/dados/useContaLinkedin'
import { Logo } from '@/compartilhado/interface'

import { usuarioAtual } from '../dados/dadosSimulados'
import { navegacaoPrincipal, redes } from '../dados/navegacao'
import styles from './BarraLateral.module.css'
import { ItemBarraLateral } from './ItemBarraLateral'
import { MenuUsuario } from './MenuUsuario'

export function BarraLateral() {
  const { pathname } = useLocation()
  const { conta } = useContaLinkedin(pathname)
  const [recolhida, setRecolhida] = useState(false)

  const usuario = conta
    ? {
        name: conta.nome,
        accountType: 'Conta do LinkedIn',
        initials: iniciaisDoNome(conta.nome),
        imagemUrl: conta.urlFoto,
      }
    : usuarioAtual

  const alternar = () => setRecolhida((atual) => !atual)
  const rotuloAlternar = recolhida ? 'Expandir barra lateral' : 'Recolher barra lateral'

  return (
    <div className={`${styles.wrapper} ${recolhida ? styles.wrapperRecolhida : ''}`}>
      <aside id="barra-lateral" className={`${styles.sidebar} ${recolhida ? styles.recolhida : ''}`}>
        <button
          type="button"
          className={styles.logo}
          onClick={alternar}
          aria-label={rotuloAlternar}
          aria-controls="barra-lateral"
          aria-expanded={!recolhida}
          title={rotuloAlternar}
        >
          <Logo apenasMarca={recolhida} />
        </button>

        <nav className={styles.section} aria-labelledby="barra-lateral-principal">
          <h2 id="barra-lateral-principal" className={styles.sectionLabel}>
            Principal
          </h2>
          <ul className={styles.list}>
            {navegacaoPrincipal.map((item) => (
              <li key={item.to}>
                <ItemBarraLateral {...item} recolhido={recolhida} />
              </li>
            ))}
          </ul>
        </nav>

        <section className={styles.section} aria-labelledby="barra-lateral-redes">
          <div className={styles.sectionHeader}>
            <h2 id="barra-lateral-redes" className={styles.sectionLabel}>
              Suas redes
            </h2>
            <button
              type="button"
              className={styles.fecharButton}
              onClick={alternar}
              aria-label="Recolher barra lateral"
            >
              <ChevronLeft size={18} />
            </button>
          </div>
          <ul className={styles.list}>
            {redes.map((network) => (
              <li key={network.id}>
                <ItemBarraLateral
                  icon={network.icon}
                  label={network.label}
                  recolhido={recolhida}
                  trailing={
                    network.connected && <span className={styles.statusDot} title="Conectado" />
                  }
                />
              </li>
            ))}
          </ul>
        </section>

        <div className={styles.footer}>
          <ul className={styles.list}>
            <li>
              <ItemBarraLateral
                icon={Settings}
                label="Configurações"
                to={ROTAS.configuracoes}
                recolhido={recolhida}
              />
            </li>
            <li>
              <ItemBarraLateral
                icon={CircleHelp}
                label="Central de ajuda"
                href={URL_CENTRAL_AJUDA}
                recolhido={recolhida}
                trailing={<ExternalLink size={16} />}
              />
            </li>
          </ul>
        </div>

        <div className={styles.usuario}>
          <MenuUsuario {...usuario} recolhido={recolhida} />
        </div>
      </aside>

      <button
        type="button"
        className={styles.alternar}
        onClick={alternar}
        aria-label={rotuloAlternar}
        aria-controls="barra-lateral"
        aria-expanded={!recolhida}
        title={rotuloAlternar}
      >
        {recolhida ? <ChevronRight size={18} /> : <ChevronLeft size={18} />}
      </button>
    </div>
  )
}
