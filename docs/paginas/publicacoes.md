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

`GET /api/publicacoes`, do módulo `publicacoes` do backend, que lê a tabela `linkedin_publicacao`. A coluna `url` (nullable) guarda o link da publicação, a coluna `origem` (`linkedin` ou `sistema`, padrão `linkedin`) diz de onde veio a publicação, e a coluna `urn_rede` (nullable) guarda o identificador dela no LinkedIn. A tabela não tem entidade JPA, então essas colunas foram criadas com `ALTER TABLE` no banco local e precisam ser criadas à mão em outros ambientes. A imagem vem de `GET /api/publicacoes/{id}/imagem` (tabela `linkedin_publicacao_imagem`). O endereço tem `/api` porque `/publicacoes` já é a rota da tela.

## Ações do usuário

- **Nova publicação** (botão ao lado do título, ou o atalho Alt + N): abre um formulário com tipo (sua ou compartilhada), texto, link, imagem (PNG, JPEG ou WebP, até 5 MB) e a escolha "Onde essa publicação está?":
  - **Só no sistema** (`SOMENTE_SISTEMA`): grava com origem `sistema`.
  - **Já está no LinkedIn** (`JA_NO_LINKEDIN`): exige o link; grava com origem `linkedin`, sem publicar de novo.
  - **Publicar no LinkedIn agora** (`PUBLICAR_NO_LINKEDIN`): publica na conta conectada e grava com origem `linkedin` e o link devolvido pela rede. Fica desativada enquanto `GET /api/publicacoes/destinos` disser que não há permissão.
- Chamada: `POST /api/publicacoes` com multipart/form-data (`tipo`, `assunto`, `url`, `destino`, `imagem`).
- Com link cadastrado, o cartão mostra "Abrir no LinkedIn". A origem aparece no cartão como "LinkedIn" ou "Sistema".
- **Editar** (botão no cartão): altera o texto e o link salvos no sistema, por `PUT /api/publicacoes/{id}` com corpo JSON `{ assunto, url }`. Métricas, origem e `urn_rede` não mudam, e o post no LinkedIn não é alterado. Texto vazio ou link que não começa com `https://` são recusados com 400.
- **Remover** (botão no cartão, com confirmação): chama `DELETE /api/publicacoes/{id}`. Se a publicação tiver `urn_rede`, ela também é removida no LinkedIn (`DELETE /rest/posts/{urn}`). Se o LinkedIn recusar, nada é apagado aqui. Sem `urn_rede`, remove só do sistema.

## Vínculo com o LinkedIn (`urn_rede`)

- Publicações feitas pelo sistema recebem o URN que o LinkedIn devolve.
- Publicações informadas como "Já está no LinkedIn" recebem o URN extraído do link (`urn:li:activity|ugcPost|share:...`), quando ele tiver esse formato.
- Dados de um post que já existe não são lidos pela API: isso exige `r_member_social`, que é restrita. Os números e o texto vêm só do que você informar ou da exportação.

## Publicar no LinkedIn

- Usa a API de Posts (`POST https://api.linkedin.com/rest/posts`) com o token guardado em `linkedin_conta`. Imagem: `initializeUpload`, envio dos bytes e uso do URN na publicação.
- Precisa da permissão `w_member_social` (produto "Share on LinkedIn" aprovado no portal). Essa permissão entra no pedido de conexão só quando `LINKEDIN_ESCOPOS` (ou `linkedin.escopos`) incluir `w_member_social`. Sem isso, a conexão continua só para login e a publicação fica indisponível.
- Depois de mudar o escopo, a conta precisa ser reconectada para o LinkedIn conceder a permissão.
- Se o LinkedIn recusar, a API responde 409 com a mensagem para o usuário, e nada é gravado.
- Ponto de atenção: a publicação é feita antes de gravar no banco. Se a gravação falhar depois, o post existe no LinkedIn sem registro local.

## Pendências

- [ ] A data é um texto fixo da importação ("há 1 ano") e não se atualiza com o tempo.
