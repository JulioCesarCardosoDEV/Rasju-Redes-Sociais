-- Detalhes da vaga ficam numa tabela própria, ligada a linkedin_vaga por chave estrangeira (um detalhe por vaga).
CREATE TABLE linkedin_vaga_detalhe (
    vaga_id bigint PRIMARY KEY REFERENCES linkedin_vaga (id) ON DELETE CASCADE,
    descricao text,
    senioridade varchar(100),
    tipo_contrato varchar(100),
    setores varchar(500),
    candidaturas varchar(100),
    salario varchar(255),
    url_logo varchar(2048),
    url_empresa varchar(2048),
    buscado_em timestamptz NOT NULL DEFAULT now()
);

-- Move os detalhes já buscados antes de sair das colunas de linkedin_vaga.
INSERT INTO linkedin_vaga_detalhe (vaga_id, descricao, senioridade, tipo_contrato, setores, candidaturas,
                                   salario, url_logo, url_empresa, buscado_em)
SELECT id, descricao, senioridade, tipo_contrato, setores, candidaturas,
       salario, url_logo, url_empresa, detalhes_buscados_em
FROM linkedin_vaga
WHERE detalhes_buscados_em IS NOT NULL;

ALTER TABLE linkedin_vaga
    DROP COLUMN descricao,
    DROP COLUMN senioridade,
    DROP COLUMN tipo_contrato,
    DROP COLUMN setores,
    DROP COLUMN candidaturas,
    DROP COLUMN salario,
    DROP COLUMN url_logo,
    DROP COLUMN url_empresa,
    DROP COLUMN detalhes_buscados_em;
