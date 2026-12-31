-- Busca textual (full text search) de publicações e vagas, em português e sem diferenciar acentos.
CREATE EXTENSION IF NOT EXISTS unaccent;

-- rasju_pt reduz as palavras ao radical; rasju_simples mantém a palavra inteira, para achar pelo começo dela.
CREATE TEXT SEARCH CONFIGURATION rasju_pt (COPY = pg_catalog.portuguese);
ALTER TEXT SEARCH CONFIGURATION rasju_pt
    ALTER MAPPING FOR hword, hword_part, word WITH unaccent, portuguese_stem;

CREATE TEXT SEARCH CONFIGURATION rasju_simples (COPY = pg_catalog.simple);
ALTER TEXT SEARCH CONFIGURATION rasju_simples
    ALTER MAPPING FOR hword, hword_part, word WITH unaccent, simple;

ALTER TABLE linkedin_publicacao
    ADD COLUMN busca tsvector GENERATED ALWAYS AS (
        to_tsvector('rasju_pt'::regconfig, coalesce(assunto, ''))
        || to_tsvector('rasju_simples'::regconfig, coalesce(assunto, ''))
    ) STORED;

ALTER TABLE linkedin_vaga
    ADD COLUMN busca tsvector GENERATED ALWAYS AS (
        to_tsvector('rasju_pt'::regconfig,
            titulo || ' ' || empresa || ' ' || coalesce(localizacao, ''))
        || to_tsvector('rasju_simples'::regconfig,
            titulo || ' ' || empresa || ' ' || coalesce(localizacao, ''))
    ) STORED;

ALTER TABLE linkedin_vaga_detalhe
    ADD COLUMN busca tsvector GENERATED ALWAYS AS (
        to_tsvector('rasju_pt'::regconfig,
            coalesce(descricao, '') || ' ' || coalesce(senioridade, '') || ' '
            || coalesce(tipo_contrato, '') || ' ' || coalesce(setores, ''))
        || to_tsvector('rasju_simples'::regconfig,
            coalesce(descricao, '') || ' ' || coalesce(senioridade, '') || ' '
            || coalesce(tipo_contrato, '') || ' ' || coalesce(setores, ''))
    ) STORED;

CREATE INDEX idx_linkedin_publicacao_busca ON linkedin_publicacao USING gin (busca);
CREATE INDEX idx_linkedin_vaga_busca ON linkedin_vaga USING gin (busca);
CREATE INDEX idx_linkedin_vaga_detalhe_busca ON linkedin_vaga_detalhe USING gin (busca);
CREATE INDEX idx_linkedin_publicacao_conta ON linkedin_publicacao (conta_id);
