# Layout base (`app-layout`)

Pasta: `frontend/src/widgets/app-layout/`

Estrutura comum a todas as telas: [barra lateral](sidebar.md) à esquerda e área de conteúdo à direita.

```
┌──────────┬──────────────────────────┐
│ Sidebar  │  <main>                  │
│ (230px)  │   a página da rota atual │
│          │   (padding 32px, rola)   │
└──────────┴──────────────────────────┘
```

- `ui/AppLayout.tsx` renderiza `<Sidebar />` e `<main>` com `<Outlet />`.
- É usado em `app/router.tsx` como elemento pai de todas as rotas. Por isso a barra lateral não é recarregada ao trocar de tela.

## O que é o `<Outlet />`

`Outlet` (do React Router) é um **espaço reservado**: o lugar onde a tela da rota atual aparece dentro do layout pai.

O layout é a moldura, e o `Outlet` é a janela onde cada tela é encaixada:

```
URL /contatos      →  Sidebar  +  <Outlet /> vira <ContatosPage />
URL /calendario    →  Sidebar  +  <Outlet /> vira <CalendarioPage />
```

Como funciona: no `router.tsx`, as telas são `children` do `AppLayout`. Quando a URL muda, o React Router troca **só o conteúdo do `Outlet`**. A `Sidebar`, que está fora dele, continua no lugar.

Sem o `Outlet` no `AppLayout`, as telas filhas nunca seriam mostradas, e só a barra lateral apareceria.

## Quando mexer aqui

- Mudar o espaçamento ou a rolagem da área de conteúdo: `ui/AppLayout.module.css`.
- Criar uma tela **sem** barra lateral (ex.: login): coloque a rota fora do elemento `AppLayout` em `app/router.tsx`.
