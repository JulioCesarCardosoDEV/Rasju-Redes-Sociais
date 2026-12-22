# Design tokens

Arquivo: `frontend/src/compartilhado/styles/tokens.css`

É o único lugar onde cores, fontes, espaçamentos e raios são definidos. Os componentes usam `var(--nome)`. Para mudar a identidade visual, edite só esse arquivo.

```css
.exemplo {
  color: var(--color-text);
  padding: var(--space-4);
}
```

## `tokens.css` e `global.css`: qual a diferença?

São dois arquivos em `frontend/src/compartilhado/styles/`, com papéis diferentes.

| | `tokens.css` | `global.css` |
|---|---|---|
| **O que é** | O **dicionário de valores** do visual | As **regras base** aplicadas à página inteira |
| **Contém** | Só variáveis: `--color-primary: #27689b` | Regras de CSS normais: `body { ... }`, `a { ... }` |
| **Sozinho, muda a tela?** | Não. Variável só vale quando alguém a usa | Sim. Afeta tudo que existe na página |
| **Quem usa** | Todos os `.module.css` via `var(--nome)` | O navegador, automaticamente, em todos os elementos |
| **Analogia** | A paleta de tintas e a régua | A pintura da parede antes de colocar os móveis |

### `tokens.css`: o dicionário

Em vez de escrever `#27689b` em vários arquivos, damos um **nome** ao valor e usamos o nome:

```css
/* tokens.css: define uma vez */
--color-primary: #27689b;

/* Badge.module.css, ItemBarraLateral.module.css...: usam o nome */
color: var(--color-primary);
```

Vantagem: para mudar o azul do sistema inteiro, você edita **uma linha** em `tokens.css`. Os componentes mudam sozinhos.

### `global.css`: a base da página

Ele é carregado uma vez em `main.tsx` e faz o seguinte:

| Trecho | Para que serve |
|---|---|
| `@import '@fontsource-variable/inter'` | Carrega a fonte Inter |
| `@import './tokens.css'` | Disponibiliza as variáveis para o sistema inteiro |
| `box-sizing: border-box` | Faz `width` e `height` já incluírem padding e borda. Sem isso, as medidas ficam imprevisíveis |
| `html, body, #root { height: 100% }` | Deixa o app ocupar a altura toda da tela (a barra lateral depende disso) |
| `body { font-family, color, background }` | Define fonte, cor e fundo padrão de tudo |
| `margin: 0` em títulos e parágrafos, `list-style: none` em listas | Remove os espaçamentos e marcadores que o navegador coloca por padrão |
| `a { color: inherit; text-decoration: none }` | Links sem azul e sem sublinhado padrão |
| `button { ... }` | Botões sem a aparência padrão do navegador |
| `:focus-visible` | Contorno azul quando se navega pelo teclado (acessibilidade) |

Isso é chamado de **reset de CSS**: apagar os estilos padrões do navegador, que variam entre Chrome, Firefox e Safari, para o sistema começar de uma base igual em todos.

### Ordem de carregamento

```
main.tsx → importa global.css → que importa a fonte e o tokens.css
```

É por isso que `var(--color-primary)` funciona em qualquer componente: os tokens são carregados antes de tudo.

### Qual editar?

| Quero... | Edite |
|---|---|
| Mudar uma cor, tamanho de fonte ou espaçamento do sistema | `tokens.css` |
| Adicionar uma nova cor ou espaçamento | `tokens.css` |
| Mudar a fonte padrão | `tokens.css` (`--font-sans`) e o `@import` da fonte em `global.css` |
| Mudar algo que vale para a página toda (ex.: cor do contorno de foco) | `global.css` |
| Estilizar um componente específico | O `.module.css` do componente, nunca o `global.css` |

## Cores

| Token | Valor | Uso |
|---|---|---|
| `--color-primary` | `#27689b` | Cor de ação; item ativo do menu |
| `--color-primary-soft` | `#dcebf6` | Fundo do item ativo |
| `--color-brand` | `#365f7d` | Logo |
| `--color-accent` | `#487fa6` | Ícones e links de destaque |
| `--color-text` | `#293d4c` | Texto principal |
| `--color-text-muted` | `#68686c` | Texto secundário (itens do menu) |
| `--color-text-subtle` | `#8494a8` | Descrições e ícones discretos |
| `--color-text-badge` | `#66717e` | Texto dentro do Badge |
| `--color-text-on-dark` | `#ffffff` | Texto sobre fundo escuro |
| `--color-bg` | `#ffffff` | Fundo geral |
| `--color-surface` | `#f7f9fb` | Fundo de cards e hover |
| `--color-surface-strong` | `#ecf2f6` | Fundo do avatar do workspace |
| `--color-surface-badge` | `#f0f3f6` | Fundo do Badge |
| `--color-border` | `#e6ecf1` | Bordas e divisórias |
| `--color-success` | `#54a68c` | Status "conectado" |
| `--color-avatar-bg` | `#e9e1d7` | Fundo do avatar de usuário |
| `--color-avatar-text` | `#7c7063` | Iniciais do avatar de usuário |
| `--color-avatar-workspace-text` | `#5c7e94` | Iniciais do avatar do workspace |

## Tipografia

Fonte: **Inter** (variável), com fallback para a fonte do sistema.

| Token | Valor |
|---|---|
| `--font-sans` | `'Inter Variable', system-ui, ...` |
| `--font-size-xs` | 11px |
| `--font-size-sm` | 12px |
| `--font-size-md` | 13px |
| `--font-size-lg` | 14px |
| `--font-weight-regular` / `-medium` / `-semibold` | 400 / 500 / 600 |
| `--letter-spacing-caps` | 0.12em (títulos em maiúsculas) |

## Espaçamento (escala de 4px)

`--space-1` 4px · `--space-2` 8px · `--space-3` 12px · `--space-4` 16px · `--space-5` 20px · `--space-6` 24px · `--space-8` 32px

## Raios de borda

`--radius-sm` 4px · `--radius-md` 6px · `--radius-lg` 8px · `--radius-full` 999px (círculo)

## Layout

`--largura-barra-lateral`: 230px

## Como adicionar um token

1. Adicione a variável em `tokens.css`, no grupo certo.
2. Use `var(--nome)` no CSS do componente.
3. Atualize esta tabela.

Se um valor aparece em mais de um lugar, ele deve virar token.
