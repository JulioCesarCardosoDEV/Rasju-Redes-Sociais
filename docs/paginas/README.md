# Páginas (telas)

Pasta: `frontend/src/pages/`. Cada tela é uma slice com `ui/NomePage.tsx` e um `index.ts` que exporta a página.

Todas as rotas são declaradas em `frontend/src/app/router.tsx`, e os caminhos ficam em `frontend/src/shared/config/routes.ts` (`ROUTES`).

## Lista de telas

| Tela | Rota | Onde está o código | No menu | Estado |
|---|---|---|---|---|
| Visão geral | `/visao-geral` | `pages/visao-geral/` | Principal | Provisória |
| Desempenho | `/desempenho` | `pages/desempenho/` | Principal | Provisória |
| Publicações | `/publicacoes` | `pages/publicacoes/` | Principal | Provisória |
| [Calendário](calendario.md) | `/calendario` | `pages/calendario/` | Principal | Provisória |
| Contatos | `/contatos` | `pages/contatos/` | Principal | Provisória |
| Configurações | `/configuracoes` | `pages/configuracoes/` | Rodapé | Provisória |

A rota `/` redireciona para `/visao-geral`.

**Provisória** = mostra só o título e o texto "Esta tela ainda será construída" (componente `PagePlaceholder`).

## Como achar o que você procura

| Quero mexer em... | Vá para |
|---|---|
| O conteúdo de uma tela | `pages/<nome>/ui/<Nome>Page.tsx` |
| O endereço (URL) de uma tela | `shared/config/routes.ts` |
| Quais telas existem e em qual rota | `app/router.tsx` |
| O item da tela no menu lateral | `widgets/sidebar/model/navigation.ts` |
| O que é comum a todas as telas | [app-layout](../widgets/app-layout.md) |

## Documentar uma tela

Quando uma tela ganhar conteúdo, crie `docs/paginas/<nome>.md` usando o [modelo](_modelo.md) e troque o link na tabela acima. Para criar uma tela nova, veja [adicionar-pagina](../guias/adicionar-pagina.md).
