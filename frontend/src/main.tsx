import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'

import { Aplicativo } from '@/aplicacao/Aplicativo'
import '@/compartilhado/estilos/global.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <Aplicativo />
  </StrictMode>,
)
