# Documentação — Rasju Redes Sociais

Documentação do projeto, em Markdown. Fica na raiz, ao lado de `frontend/`, porque cobre o projeto inteiro e não só o código do frontend.

## Índice

| Documento | O que explica |
|---|---|
| [arquitetura.md](arquitetura.md) | Como o código é organizado (camadas, slices, segments) e as regras de import |
| [design-tokens.md](design-tokens.md) | Cores, fontes, espaçamentos e raios do sistema |
| [componentes/shared-ui.md](componentes/shared-ui.md) | Componentes genéricos reutilizáveis (Avatar, Badge, Logo...) |
| [widgets/barra-lateral.md](widgets/barra-lateral.md) | Barra lateral: partes, dados e comportamento |
| [widgets/app-layout.md](widgets/app-layout.md) | Estrutura comum a todas as telas |
| [paginas/README.md](paginas/README.md) | Lista de telas, rotas e onde achar cada uma |
| [guias/adicionar-pagina.md](guias/adicionar-pagina.md) | Passo a passo para criar uma nova tela |
| [banco.md](banco.md) | Banco PostgreSQL no Docker, migrations com Flyway e as tabelas |

## Como rodar o projeto

```
cd frontend
npm install     # só na primeira vez
npm run dev     # abre em http://localhost:5173
```

Outros comandos (dentro de `frontend/`):

| Comando | Para quê |
|---|---|
| `npm run build` | Checa os tipos e gera a versão de produção |
| `npm run lint` | Procura problemas de código |
| `npm run preview` | Serve a versão gerada pelo build |

## Tecnologias

- React 19 + TypeScript
- Vite (servidor de desenvolvimento e build)
- React Router (navegação entre telas)
- CSS Modules + variáveis CSS (estilo)
- Lucide React (ícones)
- Fonte Inter (`@fontsource-variable/inter`)

## Estado atual

- Pronto: estrutura de pastas, tokens de design, barra lateral, layout base, navegação entre as 6 telas.
- Provisório: todas as telas mostram só um título ("Esta tela ainda será construída").
- Dados fictícios (mock): workspace, usuário e contador de publicações da barra lateral.
- Backend (Spring Boot) com banco PostgreSQL e migrations, ver [banco.md](banco.md). Ainda não há login nem testes automatizados no frontend.

## Como manter esta documentação

- Um assunto por arquivo.
- Quando criar ou mudar uma tela ou componente, atualize o arquivo correspondente.
- Novas pastas dentro de `docs/` seguem o mesmo padrão: um `README.md` de índice e um arquivo por assunto.
