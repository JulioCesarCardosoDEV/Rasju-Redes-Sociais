# Páginas (telas)

Pasta: `frontend/src/paginas/`. Cada tela é uma slice com `interface/NomePage.tsx` e um `index.ts` que exporta a página.

Todas as rotas são declaradas em `frontend/src/app/router.tsx`, e os caminhos ficam em `frontend/src/compartilhado/config/routes.ts` (`ROTAS`).

## Lista de telas

| Tela | Rota | Onde está o código | No menu | Estado |
|---|---|---|---|---|
| Visão geral | `/visao-geral` | `paginas/visao-geral/` | Principal | Provisória |
| Desempenho | `/desempenho` | `paginas/desempenho/` | Principal | Provisória |
| [Publicações](publicacoes.md) | `/publicacoes` | `paginas/publicacoes/` | Principal | Pronta (só leitura) |
| [Calendário](calendario.md) | `/calendario` | `paginas/calendario/` | Principal | Provisória |
| Contatos | `/contatos` | `paginas/contatos/` | Principal | Provisória |
| Configurações | `/configuracoes` | `paginas/configuracoes/` | Rodapé | Provisória |

A rota `/` redireciona para `/visao-geral`.

**Provisória** = mostra só o título e o texto "Esta tela ainda será construída" (componente `PlaceholderPagina`).

## Como achar o que você procura

| Quero mexer em... | Vá para |
|---|---|
| O conteúdo de uma tela | `paginas/<nome>/interface/Pagina<Nome>.tsx` |
| O endereço (URL) de uma tela | `compartilhado/config/routes.ts` |
| Quais telas existem e em qual rota | `app/router.tsx` |
| O item da tela no menu lateral | `widgets/barra-lateral/model/navigation.ts` |
| O que é comum a todas as telas | [app-layout](../widgets/app-layout.md) |

## Documentar uma tela

Quando uma tela ganhar conteúdo, crie `docs/paginas/<nome>.md` usando o [modelo](_modelo.md) e troque o link na tabela acima. Para criar uma tela nova, veja [adicionar-pagina](../guias/adicionar-pagina.md).
