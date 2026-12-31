# Banco de dados

## Resumo

O banco é PostgreSQL 17, rodando num container Docker. A estrutura das tabelas é controlada por migrations (Flyway): arquivos SQL numerados que rodam em ordem quando o backend sobe.

## Subir o banco

Na pasta `backend/`:

| Comando | O que faz |
|---|---|
| `docker compose up -d` | Sobe o banco em segundo plano |
| `docker compose down` | Para o banco. Os dados continuam salvos no volume |
| `docker compose down -v` | Para o banco e apaga os dados |

Antes da primeira vez, crie o arquivo `backend/.env` (ele não vai para o Git) com as variáveis abaixo:

| Variável | Obrigatória | Valor padrão |
|---|---|---|
| `POSTGRES_PASSWORD` | Sim | Nenhum. O compose não sobe sem ela |
| `POSTGRES_USER` | Não | `rasju` |
| `POSTGRES_DB` | Não | `rasju` |

Nunca cole os valores dessas variáveis em documentação, commit ou conversa.

## Onde está cada coisa

| Item | Local |
|---|---|
| Container e configuração do banco | `backend/docker-compose.yml` |
| Conexão do backend | `backend/src/main/resources/application.properties` |
| Migrations | `backend/src/main/resources/db/migration/` |
| Histórico das migrations aplicadas | Tabela `flyway_schema_history`, dentro do próprio banco |

## Migrations

### Como funcionam

- Cada arquivo é uma mudança na estrutura, com nome `V<número>__<descrição>.sql`. Exemplo: `V2__publicacoes_com_imagem.sql`.
- Ao subir o backend, o Flyway roda só as migrations que ainda não estão em `flyway_schema_history`, em ordem numérica.
- `spring.jpa.hibernate.ddl-auto=validate`: o Hibernate não cria nem altera tabelas. Ele só confere se as entidades JPA batem com o banco. Se uma entidade mudar sem migration correspondente, o backend não sobe.
- Em banco que já existia antes do Flyway, a `V1` foi registrada como aplicada (baseline) e não foi executada de novo.

### Regras

1. **Nunca edite uma migration que já foi aplicada.** Ela pode estar rodando no banco de outra pessoa, e o Flyway acusa a diferença de checksum. Mudança nova vai em arquivo novo.
2. **Uma migration por mudança.** Uma mudança pode criar várias tabelas, desde que estejam relacionadas.
3. **Só estrutura.** Migration não deve conter dados pessoais, tokens ou senhas. Dados de teste devem ficar fora do repositório.
4. **Sem `down`.** A versão gratuita do Flyway não desfaz migrations. Para corrigir algo, crie uma migration nova que faça o contrário.

### Como criar uma migration nova

1. Veja o último número em `backend/src/main/resources/db/migration/`.
2. Crie o arquivo com o próximo número. Exemplo: se a última é `V1`, crie `V2__descricao_curta.sql`.
3. Escreva o SQL da mudança (`CREATE TABLE`, `ALTER TABLE` etc.).
4. Suba o backend. O Flyway aplica a migration sozinho.
5. Confira o histórico:

```
docker exec rasju-postgres psql -U rasju -d rasju -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
```

Se a coluna `success` mostrar `f` para a migration nova, ela falhou. O PostgreSQL desfaz as alterações daquele arquivo, mas o Flyway registra a falha no histórico. Antes de tentar de novo, não edite a linha do histórico à mão: o projeto ainda não tem um comando de reparo configurado.

### Antes de migrações arriscadas

Faça um backup. Migrations que apagam coluna ou tabela não têm volta sem ele:

```
docker exec rasju-postgres pg_dump -U rasju rasju > backup.sql
```

Guarde o backup fora do repositório.

## Tabelas

A `V1` cria 27 tabelas. Destas, 11 são usadas pelo código:

- Conta e perfil do LinkedIn: `linkedin_conta`, `linkedin_perfil`, `linkedin_experiencia`, `linkedin_formacao`, `linkedin_certificacao`, `linkedin_habilidade`, `linkedin_idioma`, `linkedin_projeto`, `linkedin_foto`
- Publicações: `linkedin_publicacao`, `linkedin_publicacao_imagem`

As outras 16 existem no banco, mas nenhum código do repositório as usa: `linkedin_aprendizado`, `linkedin_busca`, `linkedin_candidatura`, `linkedin_comentario`, `linkedin_compartilhamento`, `linkedin_email`, `linkedin_empresa_seguida`, `linkedin_evento`, `linkedin_grupo`, `linkedin_item_salvo`, `linkedin_metrica`, `linkedin_pagamento`, `linkedin_preferencia_vaga`, `linkedin_reacao`, `linkedin_vaga_salva`, `linkedin_voto`.

## Busca textual

A `V5` adiciona a coluna gerada `busca` (tsvector) com índice GIN em `linkedin_publicacao`, `linkedin_vaga` e `linkedin_vaga_detalhe`. Ela usa a extensão `unaccent` e duas configurações: `rasju_pt` (radical da palavra) e `rasju_simples` (começo da palavra). As tabelas de vagas são `linkedin_vaga` e `linkedin_vaga_detalhe`.

## Testes

Os testes do backend rodam no banco `rasju` configurado em `application.properties`. Não existe um banco separado para teste. Cada teste faz rollback do que grava, mas um banco de teste próprio ainda não foi configurado.

## Como manter esta documentação

- Quando criar uma migration, adicione uma linha na lista de tabelas, se a tabela for usada pelo código.
- Quando configurar um banco de teste separado, atualize a seção Testes.
