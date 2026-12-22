import { createBrowserRouter, Navigate } from 'react-router'

import { CalendarioPage } from '@/pages/calendario'
import { ConfiguracoesPage } from '@/pages/configuracoes'
import { ContatosPage } from '@/pages/contatos'
import { DesempenhoPage } from '@/pages/desempenho'
import { PublicacoesPage } from '@/pages/publicacoes'
import { VisaoGeralPage } from '@/pages/visao-geral'
import { ROUTES } from '@/shared/config'
import { AppLayout } from '@/widgets/app-layout'
import { DocumentacaoPage } from '@/pages/documentacao'

export const router = createBrowserRouter([
  {
    element: <AppLayout />,
    children: [
      { index: true, element: <Navigate to={ROUTES.visaoGeral} replace /> },
      { path: ROUTES.visaoGeral, element: <VisaoGeralPage /> },
      { path: ROUTES.desempenho, element: <DesempenhoPage /> },
      { path: ROUTES.publicacoes, element: <PublicacoesPage /> },
      { path: ROUTES.calendario, element: <CalendarioPage /> },
      { path: ROUTES.contatos, element: <ContatosPage /> },
      { path: ROUTES.configuracoes, element: <ConfiguracoesPage /> },
      { path: ROUTES.documentacao, element: <DocumentacaoPage /> },
    ],
  },
])
