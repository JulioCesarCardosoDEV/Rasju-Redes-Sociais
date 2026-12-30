-- Detalhes da vaga, buscados só quando o usuário abre a vaga. Enquanto detalhes_buscados_em for nulo, os campos ainda não foram buscados.
ALTER TABLE linkedin_vaga
    ADD COLUMN descricao text,
    ADD COLUMN senioridade varchar(100),
    ADD COLUMN tipo_contrato varchar(100),
    ADD COLUMN setores varchar(500),
    ADD COLUMN candidaturas varchar(100),
    ADD COLUMN salario varchar(255),
    ADD COLUMN url_logo varchar(2048),
    ADD COLUMN url_empresa varchar(2048),
    ADD COLUMN detalhes_buscados_em timestamptz;
