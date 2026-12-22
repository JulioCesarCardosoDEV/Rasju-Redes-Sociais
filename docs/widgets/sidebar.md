# Barra lateral (sidebar)

Pasta: `frontend/src/widgets/sidebar/`
Uso: aparece em todas as telas, dentro do [app-layout](app-layout.md).

## Estrutura de arquivos

```
widgets/sidebar/
├── index.ts                     exporta só <Sidebar />
├── model/
│   ├── navigation.ts            itens do menu e redes
│   └── mock.ts                  workspace e usuário (dados fictícios)
└── ui/
    ├── Sidebar.tsx              monta tudo
    ├── SidebarItem.tsx          cada linha clicável do menu
    ├── WorkspaceSwitcher.tsx    card "Studio Social"
    ├── HelpCard.tsx             card "Conexões que vão além"
    └── UserMenu.tsx             usuário no rodapé
    (cada .tsx tem um .module.css com o mesmo nome)
```

## O que aparece, de cima para baixo

| Bloco | Componente | Observações |
|---|---|---|
| Logo | `Logo` (shared) | |
| Workspace | `WorkspaceSwitcher` | Nome, descrição e seta. Ainda sem ação ao clicar |
| **Principal** | `SidebarItem` × 5 | Visão geral, Desempenho, Publicações (com contador), Calendário, Contatos |
| **Suas redes** | `SidebarItem` | LinkedIn com ponto verde (conectado). O botão `+` ainda não faz nada |
| Card de ajuda | `HelpCard` | Link "Explore a central de ajuda" |
| Rodapé | `SidebarItem` × 2 | Configurações (tela) e Central de ajuda (link externo) |
| Usuário | `UserMenu` | Avatar, nome e tipo de conta. Ainda sem ação ao clicar |

## Onde mudar cada coisa

| Quero... | Edite |
|---|---|
| Adicionar, remover ou renomear item do menu principal | `model/navigation.ts` → `mainNavigation` |
| Adicionar uma rede social | `model/navigation.ts` → `networks` |
| Trocar nome do workspace ou do usuário | `model/mock.ts` |
| Mudar o contador de Publicações | `model/navigation.ts` (campo `badge`, hoje fixo em 12) |
| Mudar cores ou espaçamentos | `shared/styles/tokens.css` (veja [design-tokens](../design-tokens.md)) |
| Mudar a URL da central de ajuda | `shared/config/routes.ts` → `HELP_CENTER_URL` |
| Mudar largura da barra | `--sidebar-width` em `tokens.css` |

## Comportamento

- **Item ativo:** o `SidebarItem` com `to` usa `NavLink`, do React Router, que sabe qual rota está aberta. O ativo ganha fundo azul claro, texto azul em negrito e uma barra de 3px na borda esquerda da barra lateral.
- **Três tipos de item**, escolhidos pelas props do `SidebarItem`:
  - `to="/rota"`: link interno
  - `href="https://..."`: link externo (abre em nova aba)
  - nenhuma das duas: botão
- **Altura:** ocupa 100% da altura da tela. O card de ajuda e o rodapé ficam colados embaixo; em telas baixas a barra rola.

## Pendências

- Dados reais de workspace, usuário e contador (hoje mock).
- Ação do `+` de redes, do seletor de workspace e do menu do usuário.
- Item LinkedIn ainda não leva a nenhuma tela.
- URL real da central de ajuda.
- Versão responsiva (celular).
