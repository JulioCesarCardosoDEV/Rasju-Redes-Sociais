# Guia: adicionar uma nova tela

Exemplo: criar a tela **Relatórios** em `/relatorios`.

## 1. Criar a rota

Em `frontend/src/compartilhado/config/routes.ts`:

```ts
export const ROTAS = {
  // ...
  relatorios: '/relatorios',
} as const
```

## 2. Criar a página

```
frontend/src/paginas/relatorios/
├── index.ts
└── interface/
    └── RelatoriosPage.tsx
```

`interface/RelatoriosPage.tsx`:

```tsx
import { PlaceholderPagina } from '@/compartilhado/ui'

export function RelatoriosPage() {
  return <PlaceholderPagina title="Relatórios" />
}
```

`index.ts`:

```ts
export { RelatoriosPage } from './interface/RelatoriosPage'
```

## 3. Registrar no roteador

Em `frontend/src/app/router.tsx`, importe a página e adicione dentro de `children`:

```tsx
import { RelatoriosPage } from '@/paginas/relatorios'

{ path: ROTAS.relatorios, element: <RelatoriosPage /> },
```

## 4. Colocar no menu lateral (se for o caso)

Em `frontend/src/widgets/barra-lateral/model/navigation.ts`, adicione em `navegacaoPrincipal`:

```ts
import { FileChartColumn } from 'lucide-react'

{ label: 'Relatórios', to: ROTAS.relatorios, icon: FileChartColumn },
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

- **Tela abre em branco ou 404:** esqueceu o passo 3 (roteador).
- **Item do menu não fica azul:** o `to` do menu deve ser exatamente o mesmo caminho da rota. Use sempre `ROTAS`.
- **Erro de import `@/...`:** reinicie o `npm run dev` e confira o `tsconfig.app.json`.
