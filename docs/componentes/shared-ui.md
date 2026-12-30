# Componentes compartilhados (`compartilhado/ui`)

Pasta: `frontend/src/compartilhado/interface/`

Peças genéricas, sem regra de negócio, que servem em qualquer tela. Importe sempre pelo índice:

```ts
import { Avatar, Badge, Logo } from '@/compartilhado/ui'
```

| Componente | Props | O que é |
|---|---|---|
| `Avatar` | `initials`, `variant` (`'user'` círculo, `'workspace'` quadrado arredondado) | Iniciais em fundo colorido |
| `Badge` | `children` | Etiqueta pequena com um valor, como o "12" ao lado de Publicações |
| `Logo` | `size` (padrão 40) | Quadrado azul com o "H" vazado |
| `IconeLinkedin` | `size`, `className` | Ícone de marca do LinkedIn (o Lucide não tem ícones de marca) |
| `CabecalhoPagina` | `titulo`, `subtitulo?`, `acao?` | Título da tela, linha de apoio abaixo dele e botão à direita |
| `DicaAtalho` | `atalho` | Etiqueta com o atalho dentro de um botão. Os atalhos ficam na lista `ATALHOS` (`Atalho/atalhos.ts`), que também aparece em Configurações; a tecla vem do hook `useAtalho(atalho, acao)`, ignorado quando há uma janela aberta. O usuário pode desativar os atalhos em Configurações (salvo no navegador) |
| `PlaceholderPagina` | `title` | Conteúdo provisório das telas ainda não construídas |

## Como ler as props

Props são os **argumentos** de um componente, do mesmo jeito que parâmetros de uma função. Quem usa o componente passa valores como atributos:

```tsx
<Avatar initials="JC" variant="user" />
```

### O contrato (`interface`)

```ts
interface AvatarProps {
  initials: string               // obrigatória (sem ?)
  variant?: 'workspace' | 'user' // opcional (tem ?)
}
```

A `interface` descreve o formato aceito. Se você esquecer uma prop obrigatória ou passar um valor fora do permitido, o TypeScript acusa o erro antes de rodar:

```tsx
<Avatar />                          // erro: falta initials
<Avatar initials="JC" variant="x" /> // erro: "x" não é 'workspace' nem 'user'
```

### Valor padrão

```ts
export function Avatar({ initials, variant = 'user' }: AvatarProps)
```

Se `variant` não for passada, ela vale `'user'`. Por isso `<Avatar initials="JC" />` já sai como círculo.

### Como `variant` vira estilo

Cada `.module.css` gera um objeto `styles` com as classes do arquivo. Com `Avatar.module.css` tendo `.workspace` e `.user`:

```ts
styles.workspace  // "Avatar_workspace__x7Hf2" (nome único gerado)
styles.user       // "Avatar_user__k2Lp9"
styles[variant]   // escolhe um dos dois pelo valor de variant
```

`styles[variant]` é o mesmo que `styles.user` ou `styles.workspace`, dependendo do valor. A classe `avatar` (base) é combinada com a da variante pela template string:

```tsx
className={`${styles.avatar} ${styles[variant]}`}
```

### Outros termos

- **`children`**: o conteúdo colocado entre as tags. `<Badge>12</Badge>` passa `"12"` como `children`.
- **`aria-hidden="true"`**: esconde o elemento de leitores de tela. As iniciais são decorativas, o nome da pessoa já aparece ao lado.
- **`?` (opcional)**: a prop pode não ser passada, e o componente precisa ter um valor padrão ou tratar o caso.

### Props de cada componente

| Componente | Exemplo de uso | Obrigatória? |
|---|---|---|
| `Avatar` | `<Avatar initials="S." variant="workspace" />` | `initials` |
| `Badge` | `<Badge>12</Badge>` | `children` |
| `Logo` | `<Logo />` ou `<Logo size={60} />` | não (`size` = 40) |
| `IconeLinkedin` | `<IconeLinkedin size={20} />` | não (`size` = 17) |
| `CabecalhoPagina` | `<CabecalhoPagina titulo="Vagas" subtitulo="37 vagas salvas" />` | `titulo` |
| `PlaceholderPagina` | `<PlaceholderPagina title="Contatos" />` | `title` |

Regra prática: **se a prop não tem `?`, ela é obrigatória.**

Cada componente fica em sua pasta com o `.tsx` e o `.module.css`.

## Regras

- Componentes aqui **não sabem** de contatos, publicações ou qualquer regra do negócio. O `Badge` só mostra um valor; quem decide qual valor é o código que o usa.
- Não importam de `widgets`, `pages` nem `app`.
- Estilo só com tokens (`var(--...)`).

## Adicionar um componente

1. Crie `compartilhado/interface/NomeDoComponente/NomeDoComponente.tsx` e `.module.css`.
2. Exporte em `compartilhado/interface/index.ts`.
3. Registre nesta tabela.
