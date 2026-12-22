import { RouterProvider } from 'react-router'

import { roteador } from './roteador'

export function Aplicativo() {
  return <RouterProvider router={roteador} />
}
