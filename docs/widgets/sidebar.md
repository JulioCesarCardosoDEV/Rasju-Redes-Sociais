# Barra lateral (sidebar)

Pasta: `frontend/src/widgets/barra-lateral/`
Uso: aparece em todas as telas, dentro do [app-layout](app-layout.md).

## Estrutura de arquivos

```
widgets/barra-lateral/
├── index.ts                     exporta só <BarraLateral />
├── model/
│   ├── navigation.ts            itens do menu e redes
│   └── mock.ts                  workspace e usuário (dados fictícios)
└── interface/
    ├── BarraLateral.tsx              monta tudo
    ├── ItemBarraLateral.tsx          cada linha clicável do menu
    ├── TrocadorEspaco.tsx    card "Studio Social"
    ├── CartaoAjuda.tsx             card "Conexões que vão além"
    └── MenuUsuario.tsx             usuário no rodapé
    (cada .tsx tem um .module.css com o mesmo nome)
```

## O que aparece, de cima para baixo

| Bloco | Componente | Observações |
|---|---|---|
| Logo | `Logo` (shared) | |
| Workspace | `TrocadorEspaco` | Nome, descrição e seta. Ainda sem ação ao clicar |
| **Principal** | `ItemBarraLateral` × 5 | Visão geral, Desempenho, Publicações (com contador), Calendário, Contatos |
| **Suas redes** | `ItemBarraLateral` | LinkedIn com ponto verde (conectado). O botão `+` ainda não faz nada |
| Card de ajuda | `CartaoAjuda` | Link "Explore a central de ajuda" |
| Rodapé | `ItemBarraLateral` × 2 | Configurações (tela) e Central de ajuda (link externo) |
| Usuário | `MenuUsuario` | Avatar, nome e tipo de conta. Ainda sem ação ao clicar |

## Onde mudar cada coisa

| Quero... | Edite |
|---|---|
| Adicionar, remover ou renomear item do menu principal | `model/navigation.ts` → `navegacaoPrincipal` |
| Adicionar uma rede social | `model/navigation.ts` → `redes` |
| Trocar nome do workspace ou do usuário | `model/mock.ts` |
| Mudar o contador de Publicações | `model/navigation.ts` (campo `badge`, hoje fixo em 12) |
| Mudar cores ou espaçamentos | `compartilhado/styles/tokens.css` (veja [design-tokens](../design-tokens.md)) |
| Mudar a URL da central de ajuda | `compartilhado/config/routes.ts` → `URL_CENTRAL_AJUDA` |
| Mudar largura da barra | `--largura-barra-lateral` em `tokens.css` |

## Comportamento

- **Item ativo:** o `ItemBarraLateral` com `to` usa `NavLink`, do React Router, que sabe qual rota está aberta. O ativo ganha fundo azul claro, texto azul em negrito e uma barra de 3px na borda esquerda da barra lateral.
- **Três tipos de item**, escolhidos pelas props do `ItemBarraLateral`:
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
