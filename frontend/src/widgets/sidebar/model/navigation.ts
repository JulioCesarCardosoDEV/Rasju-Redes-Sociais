import {
  BookOpen,
  CalendarDays,
  ChartLine,
  FileText,
  House,
  Users,
} from 'lucide-react'
import type { ComponentType } from 'react'

import { ROUTES } from '@/shared/config'
import { LinkedinIcon } from '@/shared/ui'

export type IconComponent = ComponentType<{ size?: number; className?: string }>

export interface NavItem {
  label: string
  to: string
  icon: IconComponent
  /** MOCK: contador fixo até existir backend. */
  badge?: number
}

export interface NetworkItem {
  id: string
  label: string
  icon: IconComponent
  connected: boolean
}

export const mainNavigation: NavItem[] = [
  { label: 'Visão geral', to: ROUTES.visaoGeral, icon: House },
  { label: 'Desempenho', to: ROUTES.desempenho, icon: ChartLine },
  { label: 'Publicações', to: ROUTES.publicacoes, icon: FileText, badge: 12 },
  { label: 'Calendário', to: ROUTES.calendario, icon: CalendarDays },
  { label: 'Contatos', to: ROUTES.contatos, icon: Users },
  { label: 'Documentação', to: ROUTES.documentacao, icon: BookOpen },
]

export const networks: NetworkItem[] = [
  { id: 'linkedin', label: 'LinkedIn', icon: LinkedinIcon, connected: true },
]
