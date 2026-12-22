# Guia: adicionar uma nova tela

Exemplo: criar a tela **Relatórios** em `/relatorios`.

## 1. Criar a rota

Em `frontend/src/shared/config/routes.ts`:

```ts
export const ROUTES = {
  // ...
  relatorios: '/relatorios',
} as const
```

## 2. Criar a página

```
frontend/src/pages/relatorios/
├── index.ts
└── ui/
    └── RelatoriosPage.tsx
```

`ui/RelatoriosPage.tsx`:

```tsx
import { PagePlaceholder } from '@/shared/ui'

export function RelatoriosPage() {
  return <PagePlaceholder title="Relatórios" />
}
```

`index.ts`:

```ts
export { RelatoriosPage } from './ui/RelatoriosPage'
```

## 3. Registrar no router

Em `frontend/src/app/router.tsx`, importe a página e adicione dentro de `children`:

```tsx
import { RelatoriosPage } from '@/pages/relatorios'

{ path: ROUTES.relatorios, element: <RelatoriosPage /> },
```

## 4. Colocar no menu lateral (se for o caso)

Em `frontend/src/widgets/sidebar/model/navigation.ts`, adicione em `mainNavigation`:

```ts
import { FileChartColumn } from 'lucide-react'

{ label: 'Relatórios', to: ROUTES.relatorios, icon: FileChartColumn },
```

Ícones disponíveis: https://lucide.dev/icons

## 5. Testar

```
cd frontend
npm run dev
npm run build    # confere os tipos
npm run lint
```

## 6. Documentar

- Adicione a tela na tabela de [paginas/README.md](../paginas/README.md).
- Quando ela ganhar conteúdo, crie `docs/paginas/relatorios.md` a partir do [modelo](../paginas/_modelo.md).

## Erros comuns

- **Tela abre em branco ou 404:** esqueceu o passo 3 (router).
- **Item do menu não fica azul:** o `to` do menu deve ser exatamente o mesmo caminho da rota. Use sempre `ROUTES`.
- **Erro de import `@/...`:** reinicie o `npm run dev` e confira o `tsconfig.app.json`.
