import { createBrowserRouter, Navigate } from 'react-router'

import { PaginaCalendario } from '@/paginas/calendario'
import { PaginaConfiguracoes } from '@/paginas/configuracoes'
import { PaginaContatos } from '@/paginas/contatos'
import { PaginaDesempenho } from '@/paginas/desempenho'
import { PaginaDetalheEmpresa, PaginaEmpresas } from '@/paginas/empresas'
import { PaginaPerfil } from '@/paginas/perfil'
import { PaginaPublicacoes } from '@/paginas/publicacoes'
import { PaginaDetalheVaga, PaginaVagas } from '@/paginas/vagas'
import { PaginaVisaoGeral } from '@/paginas/visao-geral'
import { ROTAS } from '@/compartilhado/configuracao'
import { LayoutAplicativo } from '@/widgets/layout-aplicativo'
import { PaginaDocumentacao } from '@/paginas/documentacao'

export const roteador = createBrowserRouter([
  {
    element: <LayoutAplicativo />,
    children: [
      { index: true, element: <Navigate to={ROTAS.visaoGeral} replace /> },
      { path: ROTAS.visaoGeral, element: <PaginaVisaoGeral /> },
      { path: ROTAS.desempenho, element: <PaginaDesempenho /> },
      { path: ROTAS.publicacoes, element: <PaginaPublicacoes /> },
      { path: ROTAS.vagas, element: <PaginaVagas /> },
      { path: ROTAS.vagaDetalhe, element: <PaginaDetalheVaga /> },
      { path: ROTAS.empresas, element: <PaginaEmpresas /> },
      { path: ROTAS.empresaDetalhe, element: <PaginaDetalheEmpresa /> },
      { path: ROTAS.calendario, element: <PaginaCalendario /> },
      { path: ROTAS.contatos, element: <PaginaContatos /> },
      { path: ROTAS.configuracoes, element: <PaginaConfiguracoes /> },
      { path: ROTAS.perfil, element: <PaginaPerfil /> },
      { path: ROTAS.documentacao, element: <PaginaDocumentacao /> },
    ],
  },
])
