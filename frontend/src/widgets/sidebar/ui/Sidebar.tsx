import { CircleHelp, ExternalLink, Plus, Settings } from 'lucide-react'

import { HELP_CENTER_URL, ROUTES } from '@/shared/config'
import { Logo } from '@/shared/ui'

import { currentUser, currentWorkspace } from '../model/mock'
import { mainNavigation, networks } from '../model/navigation'
import { HelpCard } from './HelpCard'
import styles from './Sidebar.module.css'
import { SidebarItem } from './SidebarItem'
import { UserMenu } from './UserMenu'
import { WorkspaceSwitcher } from './WorkspaceSwitcher'

export function Sidebar() {
  return (
    <aside className={styles.sidebar}>
      <div className={styles.logo}>
        <Logo />
      </div>

      <WorkspaceSwitcher {...currentWorkspace} />

      <nav className={styles.section} aria-labelledby="sidebar-main">
        <h2 id="sidebar-main" className={styles.sectionLabel}>
          Principal
        </h2>
        <ul className={styles.list}>
          {mainNavigation.map((item) => (
            <li key={item.to}>
              <SidebarItem {...item} />
            </li>
          ))}
        </ul>
      </nav>

      <section className={styles.section} aria-labelledby="sidebar-networks">
        <div className={styles.sectionHeader}>
          <h2 id="sidebar-networks" className={styles.sectionLabel}>
            Suas redes
          </h2>
          <button type="button" className={styles.addButton} aria-label="Adicionar rede">
            <Plus size={18} />
          </button>
        </div>
        <ul className={styles.list}>
          {networks.map((network) => (
            <li key={network.id}>
              <SidebarItem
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
          <HelpCard />
        </div>
        <ul className={styles.list}>
          <li>
            <SidebarItem icon={Settings} label="Configurações" to={ROUTES.configuracoes} />
          </li>
          <li>
            <SidebarItem
              icon={CircleHelp}
              label="Central de ajuda"
              href={HELP_CENTER_URL}
              trailing={<ExternalLink size={16} />}
            />
          </li>
        </ul>
        <div className={styles.divider} />
        <UserMenu {...currentUser} />
      </div>
    </aside>
  )
}
