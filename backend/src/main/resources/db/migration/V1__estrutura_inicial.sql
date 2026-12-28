--
-- PostgreSQL database dump
--


-- Dumped from database version 17.12 (Debian 17.12-1.pgdg13+1)
-- Dumped by pg_dump version 17.12 (Debian 17.12-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: linkedin_aprendizado; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_aprendizado (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    titulo text NOT NULL,
    descricao text,
    tipo text,
    ultimo_acesso timestamp without time zone,
    concluido_em timestamp without time zone,
    salvo boolean,
    anotacoes text
);


--
-- Name: linkedin_aprendizado_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_aprendizado_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_aprendizado_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_aprendizado_id_seq OWNED BY public.linkedin_aprendizado.id;


--
-- Name: linkedin_busca; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_busca (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    buscada_em timestamp without time zone,
    termo text
);


--
-- Name: linkedin_busca_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_busca_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_busca_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_busca_id_seq OWNED BY public.linkedin_busca.id;


--
-- Name: linkedin_candidatura; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_candidatura (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    enviada_em timestamp without time zone,
    empresa text,
    cargo text,
    url_vaga text,
    curriculo text
);


--
-- Name: linkedin_candidatura_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_candidatura_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_candidatura_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_candidatura_id_seq OWNED BY public.linkedin_candidatura.id;


--
-- Name: linkedin_certificacao; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_certificacao (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    emissor text,
    emitida_em date,
    url text,
    numero_licenca text
);


--
-- Name: linkedin_certificacao_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_certificacao_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_certificacao_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_certificacao_id_seq OWNED BY public.linkedin_certificacao.id;


--
-- Name: linkedin_comentario; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_comentario (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    realizado_em timestamp without time zone,
    link text,
    mensagem text
);


--
-- Name: linkedin_comentario_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_comentario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_comentario_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_comentario_id_seq OWNED BY public.linkedin_comentario.id;


--
-- Name: linkedin_compartilhamento; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_compartilhamento (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    realizado_em timestamp without time zone,
    link text,
    texto text,
    url_compartilhada text,
    url_midia text,
    visibilidade text
);


--
-- Name: linkedin_compartilhamento_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_compartilhamento_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_compartilhamento_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_compartilhamento_id_seq OWNED BY public.linkedin_compartilhamento.id;


--
-- Name: linkedin_conta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_conta (
    id uuid NOT NULL,
    conectada_em timestamp(6) with time zone NOT NULL,
    email character varying(255),
    linkedin_id character varying(255) NOT NULL,
    nome character varying(255),
    token_acesso character varying(2048),
    token_expira_em timestamp(6) with time zone,
    url_foto character varying(255),
    usuario_id character varying(255) NOT NULL
);


--
-- Name: linkedin_email; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_email (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    endereco text NOT NULL,
    confirmado boolean,
    principal boolean,
    atualizado_em timestamp without time zone
);


--
-- Name: linkedin_email_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_email_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_email_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_email_id_seq OWNED BY public.linkedin_email.id;


--
-- Name: linkedin_empresa_seguida; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_empresa_seguida (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    organizacao text NOT NULL,
    seguida_em timestamp without time zone
);


--
-- Name: linkedin_empresa_seguida_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_empresa_seguida_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_empresa_seguida_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_empresa_seguida_id_seq OWNED BY public.linkedin_empresa_seguida.id;


--
-- Name: linkedin_evento; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_evento (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    horario_texto text,
    status text,
    url text
);


--
-- Name: linkedin_evento_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_evento_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_evento_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_evento_id_seq OWNED BY public.linkedin_evento.id;


--
-- Name: linkedin_experiencia; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_experiencia (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    cargo text NOT NULL,
    empresa text,
    local text,
    modalidade text,
    inicio date,
    fim date,
    atual boolean DEFAULT false NOT NULL
);


--
-- Name: linkedin_experiencia_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_experiencia_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_experiencia_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_experiencia_id_seq OWNED BY public.linkedin_experiencia.id;


--
-- Name: linkedin_formacao; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_formacao (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    instituicao text NOT NULL,
    curso text,
    inicio date,
    fim date,
    grau text
);


--
-- Name: linkedin_formacao_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_formacao_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_formacao_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_formacao_id_seq OWNED BY public.linkedin_formacao.id;


--
-- Name: linkedin_foto; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_foto (
    conta_id uuid NOT NULL,
    tipo text NOT NULL,
    conteudo bytea NOT NULL,
    atualizado_em timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: linkedin_grupo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_grupo (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    descricao text,
    entrou_em timestamp without time zone,
    status text
);


--
-- Name: linkedin_grupo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_grupo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_grupo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_grupo_id_seq OWNED BY public.linkedin_grupo.id;


--
-- Name: linkedin_habilidade; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_habilidade (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    categoria text
);


--
-- Name: linkedin_habilidade_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_habilidade_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_habilidade_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_habilidade_id_seq OWNED BY public.linkedin_habilidade.id;


--
-- Name: linkedin_idioma; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_idioma (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    idioma text NOT NULL,
    nivel text
);


--
-- Name: linkedin_idioma_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_idioma_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_idioma_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_idioma_id_seq OWNED BY public.linkedin_idioma.id;


--
-- Name: linkedin_item_salvo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_item_salvo (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    url text NOT NULL,
    salvo_em timestamp without time zone
);


--
-- Name: linkedin_item_salvo_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_item_salvo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_item_salvo_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_item_salvo_id_seq OWNED BY public.linkedin_item_salvo.id;


--
-- Name: linkedin_metrica; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_metrica (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    valor text,
    periodo text
);


--
-- Name: linkedin_metrica_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_metrica_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_metrica_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_metrica_id_seq OWNED BY public.linkedin_metrica.id;


--
-- Name: linkedin_pagamento; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_pagamento (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    realizado_em timestamp without time zone,
    pais_cobranca text,
    meio_pagamento text,
    numero_fatura text,
    descricao text,
    imposto numeric(12,2),
    subtotal numeric(12,2),
    total numeric(12,2),
    moeda text
);


--
-- Name: linkedin_pagamento_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_pagamento_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_pagamento_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_pagamento_id_seq OWNED BY public.linkedin_pagamento.id;


--
-- Name: linkedin_perfil; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_perfil (
    conta_id uuid NOT NULL,
    titulo text,
    local text,
    url_perfil text,
    status_busca text,
    apresentacao text,
    trajetoria text,
    atualizado_em timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: linkedin_preferencia_vaga; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_preferencia_vaga (
    conta_id uuid NOT NULL,
    locais text[],
    tipos_vaga text[],
    cargos text[],
    empresas_desejadas text[],
    setores text[],
    porte_empresa_desejado text,
    aberto_a_recrutadores boolean,
    perfil_compartilhado_com_vagas boolean,
    visibilidade_candidato text,
    nivel_urgencia text,
    nivel_atividade text,
    faixa_inicio text,
    mensagem_apresentacao text,
    modo_transporte text,
    duracao_maxima_deslocamento text,
    endereco_partida text,
    horario_partida text,
    atualizado_em timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: linkedin_projeto; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_projeto (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    nome text NOT NULL,
    descricao text,
    inicio date,
    fim date
);


--
-- Name: linkedin_projeto_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_projeto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_projeto_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_projeto_id_seq OWNED BY public.linkedin_projeto.id;


--
-- Name: linkedin_publicacao; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_publicacao (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    tipo text NOT NULL,
    assunto text,
    publicado_em_relativo text,
    curtidas integer,
    comentarios integer,
    compartilhamentos integer,
    impressoes integer,
    url text,
    origem text DEFAULT 'linkedin'::text NOT NULL,
    urn_rede text,
    CONSTRAINT linkedin_publicacao_origem_check CHECK ((origem = ANY (ARRAY['linkedin'::text, 'sistema'::text]))),
    CONSTRAINT linkedin_publicacao_tipo_check CHECK ((tipo = ANY (ARRAY['propria'::text, 'compartilhada'::text])))
);


--
-- Name: linkedin_publicacao_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_publicacao_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_publicacao_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_publicacao_id_seq OWNED BY public.linkedin_publicacao.id;


--
-- Name: linkedin_publicacao_imagem; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_publicacao_imagem (
    publicacao_id bigint NOT NULL,
    tipo text NOT NULL,
    conteudo bytea NOT NULL
);


--
-- Name: linkedin_reacao; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_reacao (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    realizado_em timestamp without time zone,
    tipo text,
    link text
);


--
-- Name: linkedin_reacao_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_reacao_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_reacao_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_reacao_id_seq OWNED BY public.linkedin_reacao.id;


--
-- Name: linkedin_vaga_salva; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_vaga_salva (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    salva_em timestamp without time zone,
    empresa text,
    cargo text,
    url_vaga text
);


--
-- Name: linkedin_vaga_salva_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_vaga_salva_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_vaga_salva_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_vaga_salva_id_seq OWNED BY public.linkedin_vaga_salva.id;


--
-- Name: linkedin_voto; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.linkedin_voto (
    id bigint NOT NULL,
    conta_id uuid NOT NULL,
    realizado_em timestamp without time zone,
    link text,
    opcao text
);


--
-- Name: linkedin_voto_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.linkedin_voto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: linkedin_voto_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.linkedin_voto_id_seq OWNED BY public.linkedin_voto.id;


--
-- Name: linkedin_aprendizado id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_aprendizado ALTER COLUMN id SET DEFAULT nextval('public.linkedin_aprendizado_id_seq'::regclass);


--
-- Name: linkedin_busca id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_busca ALTER COLUMN id SET DEFAULT nextval('public.linkedin_busca_id_seq'::regclass);


--
-- Name: linkedin_candidatura id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_candidatura ALTER COLUMN id SET DEFAULT nextval('public.linkedin_candidatura_id_seq'::regclass);


--
-- Name: linkedin_certificacao id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_certificacao ALTER COLUMN id SET DEFAULT nextval('public.linkedin_certificacao_id_seq'::regclass);


--
-- Name: linkedin_comentario id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_comentario ALTER COLUMN id SET DEFAULT nextval('public.linkedin_comentario_id_seq'::regclass);


--
-- Name: linkedin_compartilhamento id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_compartilhamento ALTER COLUMN id SET DEFAULT nextval('public.linkedin_compartilhamento_id_seq'::regclass);


--
-- Name: linkedin_email id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_email ALTER COLUMN id SET DEFAULT nextval('public.linkedin_email_id_seq'::regclass);


--
-- Name: linkedin_empresa_seguida id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_empresa_seguida ALTER COLUMN id SET DEFAULT nextval('public.linkedin_empresa_seguida_id_seq'::regclass);


--
-- Name: linkedin_evento id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_evento ALTER COLUMN id SET DEFAULT nextval('public.linkedin_evento_id_seq'::regclass);


--
-- Name: linkedin_experiencia id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_experiencia ALTER COLUMN id SET DEFAULT nextval('public.linkedin_experiencia_id_seq'::regclass);


--
-- Name: linkedin_formacao id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_formacao ALTER COLUMN id SET DEFAULT nextval('public.linkedin_formacao_id_seq'::regclass);


--
-- Name: linkedin_grupo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_grupo ALTER COLUMN id SET DEFAULT nextval('public.linkedin_grupo_id_seq'::regclass);


--
-- Name: linkedin_habilidade id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_habilidade ALTER COLUMN id SET DEFAULT nextval('public.linkedin_habilidade_id_seq'::regclass);


--
-- Name: linkedin_idioma id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_idioma ALTER COLUMN id SET DEFAULT nextval('public.linkedin_idioma_id_seq'::regclass);


--
-- Name: linkedin_item_salvo id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_item_salvo ALTER COLUMN id SET DEFAULT nextval('public.linkedin_item_salvo_id_seq'::regclass);


--
-- Name: linkedin_metrica id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_metrica ALTER COLUMN id SET DEFAULT nextval('public.linkedin_metrica_id_seq'::regclass);


--
-- Name: linkedin_pagamento id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_pagamento ALTER COLUMN id SET DEFAULT nextval('public.linkedin_pagamento_id_seq'::regclass);


--
-- Name: linkedin_projeto id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_projeto ALTER COLUMN id SET DEFAULT nextval('public.linkedin_projeto_id_seq'::regclass);


--
-- Name: linkedin_publicacao id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_publicacao ALTER COLUMN id SET DEFAULT nextval('public.linkedin_publicacao_id_seq'::regclass);


--
-- Name: linkedin_reacao id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_reacao ALTER COLUMN id SET DEFAULT nextval('public.linkedin_reacao_id_seq'::regclass);


--
-- Name: linkedin_vaga_salva id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_vaga_salva ALTER COLUMN id SET DEFAULT nextval('public.linkedin_vaga_salva_id_seq'::regclass);


--
-- Name: linkedin_voto id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_voto ALTER COLUMN id SET DEFAULT nextval('public.linkedin_voto_id_seq'::regclass);


--
-- Name: linkedin_aprendizado linkedin_aprendizado_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_aprendizado
    ADD CONSTRAINT linkedin_aprendizado_pkey PRIMARY KEY (id);


--
-- Name: linkedin_busca linkedin_busca_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_busca
    ADD CONSTRAINT linkedin_busca_pkey PRIMARY KEY (id);


--
-- Name: linkedin_candidatura linkedin_candidatura_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_candidatura
    ADD CONSTRAINT linkedin_candidatura_pkey PRIMARY KEY (id);


--
-- Name: linkedin_certificacao linkedin_certificacao_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_certificacao
    ADD CONSTRAINT linkedin_certificacao_pkey PRIMARY KEY (id);


--
-- Name: linkedin_comentario linkedin_comentario_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_comentario
    ADD CONSTRAINT linkedin_comentario_pkey PRIMARY KEY (id);


--
-- Name: linkedin_compartilhamento linkedin_compartilhamento_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_compartilhamento
    ADD CONSTRAINT linkedin_compartilhamento_pkey PRIMARY KEY (id);


--
-- Name: linkedin_conta linkedin_conta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_conta
    ADD CONSTRAINT linkedin_conta_pkey PRIMARY KEY (id);


--
-- Name: linkedin_email linkedin_email_conta_id_endereco_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_email
    ADD CONSTRAINT linkedin_email_conta_id_endereco_key UNIQUE (conta_id, endereco);


--
-- Name: linkedin_email linkedin_email_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_email
    ADD CONSTRAINT linkedin_email_pkey PRIMARY KEY (id);


--
-- Name: linkedin_empresa_seguida linkedin_empresa_seguida_conta_id_organizacao_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_empresa_seguida
    ADD CONSTRAINT linkedin_empresa_seguida_conta_id_organizacao_key UNIQUE (conta_id, organizacao);


--
-- Name: linkedin_empresa_seguida linkedin_empresa_seguida_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_empresa_seguida
    ADD CONSTRAINT linkedin_empresa_seguida_pkey PRIMARY KEY (id);


--
-- Name: linkedin_evento linkedin_evento_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_evento
    ADD CONSTRAINT linkedin_evento_pkey PRIMARY KEY (id);


--
-- Name: linkedin_experiencia linkedin_experiencia_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_experiencia
    ADD CONSTRAINT linkedin_experiencia_pkey PRIMARY KEY (id);


--
-- Name: linkedin_formacao linkedin_formacao_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_formacao
    ADD CONSTRAINT linkedin_formacao_pkey PRIMARY KEY (id);


--
-- Name: linkedin_foto linkedin_foto_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_foto
    ADD CONSTRAINT linkedin_foto_pkey PRIMARY KEY (conta_id);


--
-- Name: linkedin_grupo linkedin_grupo_conta_id_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_grupo
    ADD CONSTRAINT linkedin_grupo_conta_id_nome_key UNIQUE (conta_id, nome);


--
-- Name: linkedin_grupo linkedin_grupo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_grupo
    ADD CONSTRAINT linkedin_grupo_pkey PRIMARY KEY (id);


--
-- Name: linkedin_habilidade linkedin_habilidade_conta_id_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_habilidade
    ADD CONSTRAINT linkedin_habilidade_conta_id_nome_key UNIQUE (conta_id, nome);


--
-- Name: linkedin_habilidade linkedin_habilidade_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_habilidade
    ADD CONSTRAINT linkedin_habilidade_pkey PRIMARY KEY (id);


--
-- Name: linkedin_idioma linkedin_idioma_conta_id_idioma_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_idioma
    ADD CONSTRAINT linkedin_idioma_conta_id_idioma_key UNIQUE (conta_id, idioma);


--
-- Name: linkedin_idioma linkedin_idioma_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_idioma
    ADD CONSTRAINT linkedin_idioma_pkey PRIMARY KEY (id);


--
-- Name: linkedin_item_salvo linkedin_item_salvo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_item_salvo
    ADD CONSTRAINT linkedin_item_salvo_pkey PRIMARY KEY (id);


--
-- Name: linkedin_metrica linkedin_metrica_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_metrica
    ADD CONSTRAINT linkedin_metrica_pkey PRIMARY KEY (id);


--
-- Name: linkedin_pagamento linkedin_pagamento_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_pagamento
    ADD CONSTRAINT linkedin_pagamento_pkey PRIMARY KEY (id);


--
-- Name: linkedin_perfil linkedin_perfil_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_perfil
    ADD CONSTRAINT linkedin_perfil_pkey PRIMARY KEY (conta_id);


--
-- Name: linkedin_preferencia_vaga linkedin_preferencia_vaga_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_preferencia_vaga
    ADD CONSTRAINT linkedin_preferencia_vaga_pkey PRIMARY KEY (conta_id);


--
-- Name: linkedin_projeto linkedin_projeto_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_projeto
    ADD CONSTRAINT linkedin_projeto_pkey PRIMARY KEY (id);


--
-- Name: linkedin_publicacao_imagem linkedin_publicacao_imagem_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_publicacao_imagem
    ADD CONSTRAINT linkedin_publicacao_imagem_pkey PRIMARY KEY (publicacao_id);


--
-- Name: linkedin_publicacao linkedin_publicacao_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_publicacao
    ADD CONSTRAINT linkedin_publicacao_pkey PRIMARY KEY (id);


--
-- Name: linkedin_reacao linkedin_reacao_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_reacao
    ADD CONSTRAINT linkedin_reacao_pkey PRIMARY KEY (id);


--
-- Name: linkedin_vaga_salva linkedin_vaga_salva_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_vaga_salva
    ADD CONSTRAINT linkedin_vaga_salva_pkey PRIMARY KEY (id);


--
-- Name: linkedin_voto linkedin_voto_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_voto
    ADD CONSTRAINT linkedin_voto_pkey PRIMARY KEY (id);


--
-- Name: linkedin_conta uk9hr45eheagulltj5gpbyai2an; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_conta
    ADD CONSTRAINT uk9hr45eheagulltj5gpbyai2an UNIQUE (usuario_id);


--
-- Name: linkedin_aprendizado linkedin_aprendizado_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_aprendizado
    ADD CONSTRAINT linkedin_aprendizado_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_busca linkedin_busca_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_busca
    ADD CONSTRAINT linkedin_busca_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_candidatura linkedin_candidatura_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_candidatura
    ADD CONSTRAINT linkedin_candidatura_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_certificacao linkedin_certificacao_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_certificacao
    ADD CONSTRAINT linkedin_certificacao_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_comentario linkedin_comentario_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_comentario
    ADD CONSTRAINT linkedin_comentario_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_compartilhamento linkedin_compartilhamento_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_compartilhamento
    ADD CONSTRAINT linkedin_compartilhamento_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_email linkedin_email_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_email
    ADD CONSTRAINT linkedin_email_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_empresa_seguida linkedin_empresa_seguida_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_empresa_seguida
    ADD CONSTRAINT linkedin_empresa_seguida_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_evento linkedin_evento_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_evento
    ADD CONSTRAINT linkedin_evento_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_experiencia linkedin_experiencia_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_experiencia
    ADD CONSTRAINT linkedin_experiencia_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_formacao linkedin_formacao_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_formacao
    ADD CONSTRAINT linkedin_formacao_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_foto linkedin_foto_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_foto
    ADD CONSTRAINT linkedin_foto_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_grupo linkedin_grupo_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_grupo
    ADD CONSTRAINT linkedin_grupo_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_habilidade linkedin_habilidade_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_habilidade
    ADD CONSTRAINT linkedin_habilidade_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_idioma linkedin_idioma_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_idioma
    ADD CONSTRAINT linkedin_idioma_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_item_salvo linkedin_item_salvo_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_item_salvo
    ADD CONSTRAINT linkedin_item_salvo_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_metrica linkedin_metrica_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_metrica
    ADD CONSTRAINT linkedin_metrica_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_pagamento linkedin_pagamento_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_pagamento
    ADD CONSTRAINT linkedin_pagamento_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_perfil linkedin_perfil_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_perfil
    ADD CONSTRAINT linkedin_perfil_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_preferencia_vaga linkedin_preferencia_vaga_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_preferencia_vaga
    ADD CONSTRAINT linkedin_preferencia_vaga_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_projeto linkedin_projeto_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_projeto
    ADD CONSTRAINT linkedin_projeto_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_publicacao linkedin_publicacao_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_publicacao
    ADD CONSTRAINT linkedin_publicacao_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_publicacao_imagem linkedin_publicacao_imagem_publicacao_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_publicacao_imagem
    ADD CONSTRAINT linkedin_publicacao_imagem_publicacao_id_fkey FOREIGN KEY (publicacao_id) REFERENCES public.linkedin_publicacao(id) ON DELETE CASCADE;


--
-- Name: linkedin_reacao linkedin_reacao_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_reacao
    ADD CONSTRAINT linkedin_reacao_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_vaga_salva linkedin_vaga_salva_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_vaga_salva
    ADD CONSTRAINT linkedin_vaga_salva_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- Name: linkedin_voto linkedin_voto_conta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.linkedin_voto
    ADD CONSTRAINT linkedin_voto_conta_id_fkey FOREIGN KEY (conta_id) REFERENCES public.linkedin_conta(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--


