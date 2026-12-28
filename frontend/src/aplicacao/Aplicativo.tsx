import { RouterProvider } from 'react-router'

import { ToastProvider } from '@/compartilhado/interface'

import { roteador } from './roteador'

export function Aplicativo() {
  return (
    <ToastProvider>
      <RouterProvider router={roteador} />
    </ToastProvider>
  )
}
