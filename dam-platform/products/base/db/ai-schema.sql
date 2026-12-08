--
-- PostgreSQL database dump
--

-- Dumped from database version 16.2
-- Dumped by pg_dump version 16.2

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: dam_ai; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA dam_ai;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: ai_evaluation; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.ai_evaluation (
    id bigint NOT NULL,
    model_name character varying(128),
    scenario character varying(128),
    score numeric(10,2),
    metrics_json text,
    comment character varying(1024),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ai_evaluation_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.ai_evaluation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_evaluation_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.ai_evaluation_id_seq OWNED BY dam_ai.ai_evaluation.id;


--
-- Name: gateway_api_key; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.gateway_api_key (
    id bigint NOT NULL,
    name character varying(128) NOT NULL,
    key_hash character varying(128) NOT NULL,
    key_prefix character varying(32),
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: gateway_api_key_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.gateway_api_key_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: gateway_api_key_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.gateway_api_key_id_seq OWNED BY dam_ai.gateway_api_key.id;


--
-- Name: knowledge_category; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.knowledge_category (
    id bigint NOT NULL,
    category_code character varying(64),
    category_name character varying(128),
    parent_id bigint,
    category_path character varying(512),
    category_level integer,
    description character varying(1024),
    sort_order integer DEFAULT 0,
    status integer DEFAULT 1,
    external_tag_id character varying(128),
    external_tag_name character varying(128),
    external_tag_color character varying(32),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    created_by character varying(128),
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    updated_by character varying(128),
    deleted_at timestamp without time zone
);


--
-- Name: knowledge_category_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.knowledge_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: knowledge_category_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.knowledge_category_id_seq OWNED BY dam_ai.knowledge_category.id;


--
-- Name: knowledge_entry; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.knowledge_entry (
    id bigint NOT NULL,
    category_id bigint,
    title character varying(255),
    metric_id bigint,
    content text,
    source_type character varying(32),
    source_id character varying(128),
    source_key character varying(255),
    tags jsonb DEFAULT '[]'::jsonb,
    vector_id character varying(200),
    external_kb_id character varying(200),
    entry_type character varying(32),
    definition text,
    usage_note text,
    aliases jsonb DEFAULT '[]'::jsonb,
    field_mappings jsonb DEFAULT '[]'::jsonb,
    related_metrics jsonb DEFAULT '[]'::jsonb,
    sql_example text,
    report_spec jsonb DEFAULT '{}'::jsonb,
    source_system character varying(128),
    owner character varying(128),
    publish_status character varying(32) DEFAULT 'DRAFT'::character varying,
    version integer DEFAULT 1,
    effective_from timestamp without time zone,
    effective_to timestamp without time zone,
    external_doc_id character varying(200),
    external_summary text,
    external_metadata jsonb DEFAULT '{}'::jsonb,
    external_tags jsonb DEFAULT '[]'::jsonb,
    external_parse_status character varying(32),
    external_updated_at timestamp without time zone,
    sync_status character varying(32) DEFAULT 'LOCAL_ONLY'::character varying,
    last_synced_at timestamp without time zone,
    last_error character varying(1024),
    embedding_status character varying(32) DEFAULT 'PENDING'::character varying,
    enabled integer DEFAULT 1,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    created_by character varying(128),
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    updated_by character varying(128),
    deleted_at timestamp without time zone
);


--
-- Name: knowledge_entry_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.knowledge_entry_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: knowledge_entry_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.knowledge_entry_id_seq OWNED BY dam_ai.knowledge_entry.id;


--
-- Name: knowledge_sync_config; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.knowledge_sync_config (
    id bigint NOT NULL,
    external_kb_id character varying(200),
    external_kb_name character varying(255),
    auto_sync integer DEFAULT 0,
    status integer DEFAULT 1,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    created_by character varying(128),
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    updated_by character varying(128)
);


--
-- Name: knowledge_sync_config_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.knowledge_sync_config_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: knowledge_sync_config_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.knowledge_sync_config_id_seq OWNED BY dam_ai.knowledge_sync_config.id;


--
-- Name: model_provider; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.model_provider (
    id bigint NOT NULL,
    name character varying(128) NOT NULL,
    base_url character varying(512) NOT NULL,
    default_model character varying(128),
    api_key_masked character varying(256),
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    api_key_cipher text,
    health_status character varying(16),
    weight integer DEFAULT 100
);


--
-- Name: model_provider_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.model_provider_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: model_provider_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.model_provider_id_seq OWNED BY dam_ai.model_provider.id;


--
-- Name: model_route; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.model_route (
    id bigint NOT NULL,
    agent_type character varying(64) NOT NULL,
    provider_id bigint NOT NULL,
    model character varying(128),
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: model_route_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.model_route_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: model_route_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.model_route_id_seq OWNED BY dam_ai.model_route.id;


--
-- Name: model_usage; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.model_usage (
    id bigint NOT NULL,
    agent_type character varying(64),
    model character varying(128),
    prompt_tokens integer DEFAULT 0,
    completion_tokens integer DEFAULT 0,
    total_tokens integer DEFAULT 0,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: model_usage_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.model_usage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: model_usage_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.model_usage_id_seq OWNED BY dam_ai.model_usage.id;


--
-- Name: prompt_template; Type: TABLE; Schema: dam_ai; Owner: -
--

CREATE TABLE dam_ai.prompt_template (
    id bigint NOT NULL,
    name character varying(128) NOT NULL,
    description character varying(1024),
    template text NOT NULL,
    model_code character varying(64),
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: prompt_template_id_seq; Type: SEQUENCE; Schema: dam_ai; Owner: -
--

CREATE SEQUENCE dam_ai.prompt_template_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: prompt_template_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_ai; Owner: -
--

ALTER SEQUENCE dam_ai.prompt_template_id_seq OWNED BY dam_ai.prompt_template.id;


--
-- Name: ai_evaluation id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.ai_evaluation ALTER COLUMN id SET DEFAULT nextval('dam_ai.ai_evaluation_id_seq'::regclass);


--
-- Name: gateway_api_key id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.gateway_api_key ALTER COLUMN id SET DEFAULT nextval('dam_ai.gateway_api_key_id_seq'::regclass);


--
-- Name: knowledge_category id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_category ALTER COLUMN id SET DEFAULT nextval('dam_ai.knowledge_category_id_seq'::regclass);


--
-- Name: knowledge_entry id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_entry ALTER COLUMN id SET DEFAULT nextval('dam_ai.knowledge_entry_id_seq'::regclass);


--
-- Name: knowledge_sync_config id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_sync_config ALTER COLUMN id SET DEFAULT nextval('dam_ai.knowledge_sync_config_id_seq'::regclass);


--
-- Name: model_provider id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_provider ALTER COLUMN id SET DEFAULT nextval('dam_ai.model_provider_id_seq'::regclass);


--
-- Name: model_route id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_route ALTER COLUMN id SET DEFAULT nextval('dam_ai.model_route_id_seq'::regclass);


--
-- Name: model_usage id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_usage ALTER COLUMN id SET DEFAULT nextval('dam_ai.model_usage_id_seq'::regclass);


--
-- Name: prompt_template id; Type: DEFAULT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.prompt_template ALTER COLUMN id SET DEFAULT nextval('dam_ai.prompt_template_id_seq'::regclass);


--
-- Name: ai_evaluation ai_evaluation_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.ai_evaluation
    ADD CONSTRAINT ai_evaluation_pkey PRIMARY KEY (id);


--
-- Name: gateway_api_key gateway_api_key_key_hash_key; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.gateway_api_key
    ADD CONSTRAINT gateway_api_key_key_hash_key UNIQUE (key_hash);


--
-- Name: gateway_api_key gateway_api_key_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.gateway_api_key
    ADD CONSTRAINT gateway_api_key_pkey PRIMARY KEY (id);


--
-- Name: knowledge_category knowledge_category_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_category
    ADD CONSTRAINT knowledge_category_pkey PRIMARY KEY (id);


--
-- Name: knowledge_entry knowledge_entry_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_entry
    ADD CONSTRAINT knowledge_entry_pkey PRIMARY KEY (id);


--
-- Name: knowledge_sync_config knowledge_sync_config_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.knowledge_sync_config
    ADD CONSTRAINT knowledge_sync_config_pkey PRIMARY KEY (id);


--
-- Name: model_provider model_provider_name_key; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_provider
    ADD CONSTRAINT model_provider_name_key UNIQUE (name);


--
-- Name: model_provider model_provider_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_provider
    ADD CONSTRAINT model_provider_pkey PRIMARY KEY (id);


--
-- Name: model_route model_route_agent_type_key; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_route
    ADD CONSTRAINT model_route_agent_type_key UNIQUE (agent_type);


--
-- Name: model_route model_route_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_route
    ADD CONSTRAINT model_route_pkey PRIMARY KEY (id);


--
-- Name: model_usage model_usage_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.model_usage
    ADD CONSTRAINT model_usage_pkey PRIMARY KEY (id);


--
-- Name: prompt_template prompt_template_pkey; Type: CONSTRAINT; Schema: dam_ai; Owner: -
--

ALTER TABLE ONLY dam_ai.prompt_template
    ADD CONSTRAINT prompt_template_pkey PRIMARY KEY (id);


--
-- Name: idx_model_usage_created; Type: INDEX; Schema: dam_ai; Owner: -
--

CREATE INDEX idx_model_usage_created ON dam_ai.model_usage USING btree (created_at);


--
-- PostgreSQL database dump complete
--

