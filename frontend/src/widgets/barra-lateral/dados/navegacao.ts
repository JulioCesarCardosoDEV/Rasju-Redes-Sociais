import {
  BookOpen,
  Briefcase,
  Building2,
  CalendarDays,
  ChartLine,
  FileText,
  House,
  Users,
} from 'lucide-react'
import type { ComponentType } from 'react'

import { ROTAS } from '@/compartilhado/configuracao'
import { IconeLinkedin } from '@/compartilhado/interface'

export type ComponenteIcone = ComponentType<{ size?: number; className?: string }>

export interface ItemNavegacao {
  label: string
  to: string
  icon: ComponenteIcone
}

export interface ItemRede {
  id: string
  label: string
  icon: ComponenteIcone
  connected: boolean
}

export const navegacaoPrincipal: ItemNavegacao[] = [
  { label: 'Visão geral', to: ROTAS.visaoGeral, icon: House },
  { label: 'Desempenho', to: ROTAS.desempenho, icon: ChartLine },
  { label: 'Publicações', to: ROTAS.publicacoes, icon: FileText },
  { label: 'Vagas', to: ROTAS.vagas, icon: Briefcase },
  { label: 'Empresas', to: ROTAS.empresas, icon: Building2 },
  { label: 'Calendário', to: ROTAS.calendario, icon: CalendarDays },
  { label: 'Contatos', to: ROTAS.contatos, icon: Users },
  { label: 'Documentação', to: ROTAS.documentacao, icon: BookOpen },
]

export const redes: ItemRede[] = [
  { id: 'linkedin', label: 'LinkedIn', icon: IconeLinkedin, connected: true },
]
