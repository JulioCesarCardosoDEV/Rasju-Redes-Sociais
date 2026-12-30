# Arquitetura

O frontend segue o **Feature-Sliced Design (FSD)** em versão enxuta: só as camadas e segmentos que já têm código existem. Documentação oficial: https://feature-sliced.design/docs

É um monolito (um único app, um deploy), organizado em camadas e construído com componentes React.

## Estrutura atual

```
frontend/src/
├── main.tsx                 ponto de entrada
├── app/                     montagem do app
│   ├── Aplicativo.tsx
│   └── roteador.tsx           todas as rotas
├── paginas/                   uma pasta por tela
│   ├── visao-geral/
│   ├── desempenho/
│   ├── publicacoes/
│   ├── calendario/
│   ├── contatos/
│   └── configuracoes/
├── widgets/                 blocos grandes usados em várias telas
│   ├── app-layout/
│   └── sidebar/
└── compartilhado/                  genérico, sem regra de negócio
    ├── interface/                  componentes reutilizáveis
    ├── styles/              tokens.css e global.css
    └── config/              rotas e constantes
```

## Conceitos

| Termo | Pergunta que responde | Exemplo |
|---|---|---|
| **Layer** (camada) | Quão reutilizável é? | `pages`, `widgets`, `shared` |
| **Slice** (fatia) | De qual assunto é? | `sidebar`, `calendario` |
| **Segment** (segmento) | Qual a função técnica do código? | `interface/`, `model/` |

Exemplo na barra lateral:

```
widgets/            ← layer
└── sidebar/        ← slice
    ├── interface/         ← segment: componentes React e CSS
    ├── model/      ← segment: dados e configuração
    └── index.ts    ← API pública da slice
```

### Segmentos usados

| Segmento | O que guarda |
|---|---|
| `interface/` | Componentes React e arquivos `.module.css` |
| `model/` | Dados, listas de configuração, regras (hoje: itens do menu e dados fictícios) |

A camada `shared` não tem slices, só segmentos e componentes soltos.

## Ordem das camadas e regra de import

```
app → pages → widgets → features → entities → shared
```

**Uma camada só importa das que estão abaixo dela.** Hoje existem `app`, `pages`, `widgets` e `shared`. `features` e `entities` serão criadas quando houver código para elas.

| Quem | Pode importar de |
|---|---|
| `app` | `pages`, `widgets`, `shared` |
| `pages` | `widgets`, `shared` |
| `widgets` | `shared` |
| `shared` | nada acima dele |

Slices da mesma camada **não se importam entre si**. Exemplo: `widgets/barra-lateral` não importa de `widgets/app-layout`. A exceção é o próprio `app-layout`, que **monta** a sidebar, então ele a usa pela API pública (`@/widgets/barra-lateral`). Quando isso acontecer em mais lugares, o certo é subir a composição para uma camada acima (`pages` ou `app`).

> O FSD oficial proíbe import entre slices da mesma camada. O `app-layout` usando a `sidebar` é um caso conhecido de tensão dessa regra. Se começar a incomodar, mova a montagem do layout para `app/`.

## API pública (`index.ts`)

Cada slice tem um `index.ts` que exporta só o que pode ser usado de fora:

```ts
// widgets/barra-lateral/index.ts
export { BarraLateral } from './interface/BarraLateral'
```

Fora da slice, importe sempre pelo `index.ts`:

```ts
import { BarraLateral } from '@/widgets/barra-lateral'            // correto
import { BarraLateral } from '@/widgets/barra-lateral/interface/BarraLateral' // evitar
```

Assim a organização interna pode mudar sem quebrar quem usa.

## Alias `@/`

`@/` aponta para `frontend/src/`. Configurado em `vite.config.ts` (para rodar) e `tsconfig.app.json` (para o editor entender).

```ts
import { ROTAS } from '@/compartilhado/config'   // em vez de ../../../compartilhado/config
```

## Features e entities (ainda não existem)

Serão criadas quando houver regra de negócio:

- `entities/`: o que as coisas **são** (ex.: tipo `Contato`, como um contato aparece em um card).
- `features/`: o que o usuário **faz** (ex.: adicionar contato, agendar publicação).

Teste para decidir entre `shared` e as demais camadas: *"esse arquivo funcionaria em outro projeto sem mudar nada?"* Se sim, `shared`. Se só faz sentido no Rasju, vai para `entities`, `features` ou `widgets`.

## Regras do dia a dia

1. Cores, fontes e espaçamentos vêm sempre de `tokens.css` (`var(--color-primary)`), nunca valores soltos.
2. Caminhos de tela vêm de `ROTAS`, nunca strings soltas (`'/contatos'`).
3. Cada componente tem seu `.module.css` ao lado.
4. Não crie pastas vazias "para o futuro".

## Leitura de dados

Toda tela que lê dados do backend usa o hook `useConsulta` (`compartilhado/dados/useConsulta.ts`). Ele mostra na hora o que já foi carregado, atualiza por trás e entrega os mesmos dados a todos que usam a mesma chave. O "Carregando" só aparece na primeira visita.

Para um dado novo, crie a função que busca e um hook pequeno por cima:

```ts
export function useContatos() {
  const { dados, carregando, erro, recarregar } = useConsulta('contatos', buscarContatos)
  return { carregando, erro, contatos: dados ?? [], recarregar }
}
```

- A função de busca é declarada fora do componente.
- Cada dado tem uma chave própria.
- Depois de cadastrar, editar ou remover, chame `recarregar`.
- A memória dura até a página ser recarregada com F5.
