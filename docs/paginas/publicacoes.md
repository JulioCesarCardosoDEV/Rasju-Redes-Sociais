# Publicações

## Resumo

Lista as publicações do usuário nas redes sociais, com as métricas de cada uma. Hoje só há dados do LinkedIn.

## Localização

| Item | Valor |
|---|---|
| Rota | `/publicacoes` (`ROTAS.publicacoes`) |
| Código | `frontend/src/paginas/publicacoes/` |
| Página principal | `interface/PaginaPublicacoes.tsx` |
| Item no menu | Sim, seção Principal, com o total de publicações |

## O que a tela mostra

| Área | O que faz | Arquivo |
|---|---|---|
| Suas publicações | As escritas pelo usuário | `interface/PaginaPublicacoes.tsx` |
| Compartilhadas por você | As de outras pessoas, com os números da publicação original | `interface/PaginaPublicacoes.tsx` |
| Cartão | Imagem (ou o assunto sobre fundo azul, se não houver), data e métricas informadas pela rede. São 4 por linha | `interface/CardPublicacao.tsx` |

## Dados

`GET /api/publicacoes`, do módulo `publicacoes` do backend, que lê a tabela `linkedin_publicacao`. A imagem vem de `GET /api/publicacoes/{id}/imagem` (tabela `linkedin_publicacao_imagem`). O endereço tem `/api` porque `/publicacoes` já é a rota da tela.

## Ações do usuário

Nenhuma ainda: a tela só mostra os dados.

## Pendências

- [ ] A data é um texto fixo da importação ("há 1 ano") e não se atualiza com o tempo.
