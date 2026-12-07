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


--
-- Name: dam_dpm; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA dam_dpm;


--
-- Name: dam_obs; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA dam_obs;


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
-- Name: ops_alert; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ops_alert (
    id bigint NOT NULL,
    title character varying(255) NOT NULL,
    severity character varying(16) DEFAULT 'WARNING'::character varying,
    status character varying(16) DEFAULT 'OPEN'::character varying,
    source character varying(128),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    resolved_at timestamp without time zone
);


--
-- Name: ops_alert_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ops_alert_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ops_alert_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ops_alert_id_seq OWNED BY dam_dpm.ops_alert.id;


--
-- Name: ops_cost; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ops_cost (
    id bigint NOT NULL,
    resource_type character varying(64),
    amount numeric(18,2) DEFAULT 0,
    period character varying(32),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    team character varying(128),
    project character varying(128)
);


--
-- Name: ops_cost_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ops_cost_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ops_cost_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ops_cost_id_seq OWNED BY dam_dpm.ops_cost.id;


--
-- Name: ops_oncall; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ops_oncall (
    id bigint NOT NULL,
    team_name character varying(128),
    person_name character varying(128),
    start_time timestamp without time zone,
    end_time timestamp without time zone,
    status character varying(16) DEFAULT 'ACTIVE'::character varying
);


--
-- Name: ops_oncall_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ops_oncall_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ops_oncall_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ops_oncall_id_seq OWNED BY dam_dpm.ops_oncall.id;


--
-- Name: sched_job; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sched_job (
    id bigint NOT NULL,
    job_code character varying(64) NOT NULL,
    name character varying(200) NOT NULL,
    job_type character varying(64) NOT NULL,
    schedule_type character varying(20) DEFAULT 'CRON'::character varying NOT NULL,
    cron_expr character varying(64),
    fixed_rate_ms bigint,
    powerjob_job_id bigint,
    enabled boolean DEFAULT true NOT NULL,
    last_run_at timestamp without time zone,
    last_status character varying(16),
    last_message text,
    run_count bigint DEFAULT 0 NOT NULL,
    description text,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sched_job; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sched_job IS '调度任务定义表—— 调度任务配置层（新增 schedule_type/powerjob_job_id，执行触发由 PowerJob 承担）';


--
-- Name: COLUMN sched_job.job_code; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.job_code IS '任务编码（唯一）';


--
-- Name: COLUMN sched_job.name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.name IS '任务名称';


--
-- Name: COLUMN sched_job.job_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.job_type IS '任务类型：QUALITY_CHECK/METADATA_SYNC/LOG_CLEAN/CUSTOM';


--
-- Name: COLUMN sched_job.schedule_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.schedule_type IS '调度类型：CRON/FIXED_RATE/API（新增）';


--
-- Name: COLUMN sched_job.cron_expr; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.cron_expr IS 'CRON 表达式（schedule_type=CRON 时必填）';


--
-- Name: COLUMN sched_job.fixed_rate_ms; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.fixed_rate_ms IS '固定频率毫秒数（schedule_type=FIXED_RATE 时使用，新增）';


--
-- Name: COLUMN sched_job.powerjob_job_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.powerjob_job_id IS 'PowerJob 侧任务ID（触发内核对接，新增）';


--
-- Name: COLUMN sched_job.enabled; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.enabled IS '是否启用';


--
-- Name: COLUMN sched_job.last_run_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.last_run_at IS '最近执行时间';


--
-- Name: COLUMN sched_job.last_status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.last_status IS '最近执行状态';


--
-- Name: COLUMN sched_job.last_message; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.last_message IS '最近执行消息';


--
-- Name: COLUMN sched_job.run_count; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.run_count IS '累计执行次数';


--
-- Name: COLUMN sched_job.description; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.description IS '任务说明';


--
-- Name: COLUMN sched_job.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.status IS '状态：1-正常 0-停用';


--
-- Name: COLUMN sched_job.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.created_at IS '创建时间';


--
-- Name: COLUMN sched_job.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.created_by IS '创建人';


--
-- Name: COLUMN sched_job.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.updated_at IS '更新时间';


--
-- Name: COLUMN sched_job.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.updated_by IS '更新人';


--
-- Name: COLUMN sched_job.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job.deleted_at IS '软删除时间（非空=已删除）';


--
-- Name: sched_job_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sched_job_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sched_job_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sched_job_id_seq OWNED BY dam_dpm.sched_job.id;


--
-- Name: sched_job_log; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sched_job_log (
    id bigint NOT NULL,
    job_id bigint NOT NULL,
    started_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    finished_at timestamp without time zone,
    duration_ms bigint,
    exec_status character varying(16),
    message text,
    powerjob_instance_id bigint,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sched_job_log; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sched_job_log IS '调度执行日志表—— 调度执行日志（新增 powerjob_instance_id 与 PowerJob 双端对账）';


--
-- Name: COLUMN sched_job_log.job_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.job_id IS '任务ID（关联 sched_job.id）';


--
-- Name: COLUMN sched_job_log.started_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.started_at IS '开始时间';


--
-- Name: COLUMN sched_job_log.finished_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.finished_at IS '结束时间';


--
-- Name: COLUMN sched_job_log.duration_ms; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.duration_ms IS '耗时（毫秒）';


--
-- Name: COLUMN sched_job_log.exec_status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.exec_status IS '执行状态：SUCCESS/FAILED/RUNNING（更名避免与审计 status 撞名）';


--
-- Name: COLUMN sched_job_log.message; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.message IS '执行消息/错误';


--
-- Name: COLUMN sched_job_log.powerjob_instance_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.powerjob_instance_id IS 'PowerJob 任务实例ID（新增，双端对账）';


--
-- Name: COLUMN sched_job_log.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.status IS '状态：1-正常 0-停用';


--
-- Name: COLUMN sched_job_log.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.created_at IS '创建时间';


--
-- Name: COLUMN sched_job_log.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.created_by IS '创建人';


--
-- Name: COLUMN sched_job_log.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.updated_at IS '更新时间';


--
-- Name: COLUMN sched_job_log.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.updated_by IS '更新人';


--
-- Name: COLUMN sched_job_log.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sched_job_log.deleted_at IS '软删除时间（非空=已删除）';


--
-- Name: sched_job_log_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sched_job_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sched_job_log_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sched_job_log_id_seq OWNED BY dam_dpm.sched_job_log.id;


--
-- Name: schedule_backfill; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.schedule_backfill (
    id bigint NOT NULL,
    job_id bigint NOT NULL,
    start_date date NOT NULL,
    end_date date NOT NULL,
    status character varying(16) DEFAULT 'PENDING'::character varying,
    created_by character varying(128),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    finished_at timestamp without time zone
);


--
-- Name: schedule_backfill_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.schedule_backfill_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: schedule_backfill_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.schedule_backfill_id_seq OWNED BY dam_dpm.schedule_backfill.id;


--
-- Name: schedule_calendar; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.schedule_calendar (
    id bigint NOT NULL,
    calendar_code character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    timezone character varying(64) DEFAULT 'Asia/Shanghai'::character varying,
    workdays text,
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: schedule_calendar_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.schedule_calendar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: schedule_calendar_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.schedule_calendar_id_seq OWNED BY dam_dpm.schedule_calendar.id;


--
-- Name: schedule_resource_group; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.schedule_resource_group (
    id bigint NOT NULL,
    code character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    cpu_limit numeric(8,2) DEFAULT 0,
    memory_gb numeric(8,2) DEFAULT 0,
    max_concurrent_tasks integer DEFAULT 0,
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    description character varying(1024),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: schedule_resource_group_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.schedule_resource_group_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: schedule_resource_group_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.schedule_resource_group_id_seq OWNED BY dam_dpm.schedule_resource_group.id;


--
-- Name: schedule_sla; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.schedule_sla (
    id bigint NOT NULL,
    job_id bigint NOT NULL,
    expected_minutes integer DEFAULT 60,
    alert_channel character varying(64),
    enabled boolean DEFAULT true,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: schedule_sla_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.schedule_sla_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: schedule_sla_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.schedule_sla_id_seq OWNED BY dam_dpm.schedule_sla.id;


--
-- Name: sys_audit_log; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_audit_log (
    id bigint NOT NULL,
    trace_id character varying(50) NOT NULL,
    session_id character varying(64) NOT NULL,
    operator_id character varying(64) NOT NULL,
    operator_ip character varying(45) NOT NULL,
    user_agent text,
    module character varying(50) NOT NULL,
    operation character varying(100),
    operation_type character varying(30),
    target_type character varying(30),
    target_id character varying(100),
    target_name character varying(200),
    request_method character varying(10),
    request_url character varying(500),
    request_params jsonb,
    response_status integer,
    response_body text,
    duration_ms integer,
    is_success boolean,
    error_message text,
    risk_level character varying(20),
    operation_time timestamp without time zone NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_audit_log; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_audit_log IS '系统操作审计表—— 系统操作审计（登录/增删改/授权等全量留痕）';


--
-- Name: COLUMN sys_audit_log.trace_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.trace_id IS '链路追踪ID';


--
-- Name: COLUMN sys_audit_log.session_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.session_id IS '会话ID';


--
-- Name: COLUMN sys_audit_log.operator_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.operator_id IS '操作人ID';


--
-- Name: COLUMN sys_audit_log.operator_ip; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.operator_ip IS '操作人IP地址';


--
-- Name: COLUMN sys_audit_log.user_agent; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.user_agent IS '客户端UA';


--
-- Name: COLUMN sys_audit_log.module; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.module IS '操作模块';


--
-- Name: COLUMN sys_audit_log.operation; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.operation IS '操作描述';


--
-- Name: COLUMN sys_audit_log.operation_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.operation_type IS '操作类型';


--
-- Name: COLUMN sys_audit_log.target_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.target_type IS '目标类型';


--
-- Name: COLUMN sys_audit_log.target_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.target_id IS '目标ID';


--
-- Name: COLUMN sys_audit_log.target_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.target_name IS '目标名称';


--
-- Name: COLUMN sys_audit_log.request_method; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.request_method IS '请求方法';


--
-- Name: COLUMN sys_audit_log.request_url; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.request_url IS '请求URL';


--
-- Name: COLUMN sys_audit_log.request_params; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.request_params IS '请求参数';


--
-- Name: COLUMN sys_audit_log.response_status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.response_status IS 'HTTP响应状态码';


--
-- Name: COLUMN sys_audit_log.response_body; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.response_body IS '响应体摘要';


--
-- Name: COLUMN sys_audit_log.duration_ms; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.duration_ms IS '响应耗时（毫秒）';


--
-- Name: COLUMN sys_audit_log.is_success; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.is_success IS '是否操作成功';


--
-- Name: COLUMN sys_audit_log.error_message; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.error_message IS '异常堆栈摘要';


--
-- Name: COLUMN sys_audit_log.risk_level; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.risk_level IS '风险等级';


--
-- Name: COLUMN sys_audit_log.operation_time; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.operation_time IS '操作时间';


--
-- Name: COLUMN sys_audit_log.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.created_at IS '创建时间';


--
-- Name: COLUMN sys_audit_log.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.status IS '状态：1-正常 0-停用';


--
-- Name: COLUMN sys_audit_log.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.created_by IS '创建人';


--
-- Name: COLUMN sys_audit_log.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.updated_at IS '更新时间';


--
-- Name: COLUMN sys_audit_log.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.updated_by IS '更新人';


--
-- Name: COLUMN sys_audit_log.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_audit_log.deleted_at IS '软删除时间（非空=已删除）';


--
-- Name: sys_audit_log_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_audit_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_audit_log_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_audit_log_id_seq OWNED BY dam_dpm.sys_audit_log.id;


--
-- Name: sys_config; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_config (
    id bigint NOT NULL,
    config_type character varying(50) NOT NULL,
    config_code character varying(50) NOT NULL,
    config_name character varying(100) NOT NULL,
    config_value text,
    description character varying(500),
    sort_order integer DEFAULT 0,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_config; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_config IS '系统配置表—— 系统参数配置（含数据源密码加密密钥等）';


--
-- Name: COLUMN sys_config.config_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.config_type IS '配置分组：SYSTEM/NOTIFY/SECURITY/JOB';


--
-- Name: COLUMN sys_config.config_code; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.config_code IS '配置键';


--
-- Name: COLUMN sys_config.config_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.config_name IS '配置名称';


--
-- Name: COLUMN sys_config.config_value; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.config_value IS '配置值';


--
-- Name: COLUMN sys_config.description; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.description IS '配置说明';


--
-- Name: COLUMN sys_config.sort_order; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.sort_order IS '排序序号';


--
-- Name: COLUMN sys_config.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.status IS '状态';


--
-- Name: COLUMN sys_config.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.created_at IS '创建时间';


--
-- Name: COLUMN sys_config.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.created_by IS '创建人';


--
-- Name: COLUMN sys_config.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.updated_at IS '更新时间';


--
-- Name: COLUMN sys_config.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.updated_by IS '更新人';


--
-- Name: COLUMN sys_config.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_config.deleted_at IS '删除时间';


--
-- Name: sys_config_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_config_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_config_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_config_id_seq OWNED BY dam_dpm.sys_config.id;


--
-- Name: sys_dict_data; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_dict_data (
    id bigint NOT NULL,
    dict_type_id integer,
    dict_label character varying(100),
    dict_value character varying(200),
    dict_extra character varying(500),
    sort_order integer,
    is_default boolean,
    remarks character varying(500),
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_dict_data; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_dict_data IS '字典数据表—— 系统级字典数据';


--
-- Name: COLUMN sys_dict_data.dict_type_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.dict_type_id IS '字典类型ID';


--
-- Name: COLUMN sys_dict_data.dict_label; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.dict_label IS '字典标签（界面展示名称，如：男、女）';


--
-- Name: COLUMN sys_dict_data.dict_value; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.dict_value IS '字典值（代码存储值，如：M、F）';


--
-- Name: COLUMN sys_dict_data.dict_extra; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.dict_extra IS '扩展值（如样式类名、颜色值等UI辅助信息）';


--
-- Name: COLUMN sys_dict_data.sort_order; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.sort_order IS '同级排序序号';


--
-- Name: COLUMN sys_dict_data.is_default; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.is_default IS '是否默认值';


--
-- Name: COLUMN sys_dict_data.remarks; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.remarks IS '备注';


--
-- Name: COLUMN sys_dict_data.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.status IS '状态';


--
-- Name: COLUMN sys_dict_data.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.created_at IS '创建时间';


--
-- Name: COLUMN sys_dict_data.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.created_by IS '创建人';


--
-- Name: COLUMN sys_dict_data.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.updated_at IS '更新时间';


--
-- Name: COLUMN sys_dict_data.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.updated_by IS '更新人';


--
-- Name: COLUMN sys_dict_data.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_data.deleted_at IS '删除时间';


--
-- Name: sys_dict_data_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_dict_data_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_dict_data_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_dict_data_id_seq OWNED BY dam_dpm.sys_dict_data.id;


--
-- Name: sys_dict_type; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_dict_type (
    id bigint NOT NULL,
    dict_type_code character varying(100),
    dict_type_name character varying(200),
    remark character varying(500),
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_dict_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_dict_type IS '通用字典类型表—— 系统级字典类型（状态/枚举类，业务码表勿放此处）';


--
-- Name: COLUMN sys_dict_type.dict_type_code; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.dict_type_code IS '字典类型编码';


--
-- Name: COLUMN sys_dict_type.dict_type_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.dict_type_name IS '字典类型名称';


--
-- Name: COLUMN sys_dict_type.remark; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.remark IS '备注';


--
-- Name: COLUMN sys_dict_type.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.status IS '状态';


--
-- Name: COLUMN sys_dict_type.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.created_at IS '创建时间';


--
-- Name: COLUMN sys_dict_type.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.created_by IS '创建人';


--
-- Name: COLUMN sys_dict_type.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.updated_at IS '更新时间';


--
-- Name: COLUMN sys_dict_type.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.updated_by IS '更新人';


--
-- Name: COLUMN sys_dict_type.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_dict_type.deleted_at IS '删除时间';


--
-- Name: sys_dict_type_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_dict_type_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_dict_type_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_dict_type_id_seq OWNED BY dam_dpm.sys_dict_type.id;


--
-- Name: sys_menu; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_menu (
    id bigint NOT NULL,
    menu_name character varying(50) NOT NULL,
    menu_type character varying(10) NOT NULL,
    parent_id bigint,
    tree_level integer DEFAULT 1,
    path character varying(200),
    component character varying(200),
    redirect character varying(200),
    icon character varying(50),
    sort_order integer DEFAULT 0,
    visible smallint DEFAULT 1 NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_menu; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_menu IS '系统菜单表—— 前端菜单树（配合角色控制可见性）';


--
-- Name: COLUMN sys_menu.menu_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.menu_name IS '菜单名称';


--
-- Name: COLUMN sys_menu.menu_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.menu_type IS '类型M-目录，C-菜单，F-按钮';


--
-- Name: COLUMN sys_menu.parent_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.parent_id IS '父菜单ID';


--
-- Name: COLUMN sys_menu.tree_level; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.tree_level IS '树层级（根为1）';


--
-- Name: COLUMN sys_menu.path; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.path IS '路由地址';


--
-- Name: COLUMN sys_menu.component; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.component IS '组件路径';


--
-- Name: COLUMN sys_menu.redirect; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.redirect IS '重定向地址';


--
-- Name: COLUMN sys_menu.icon; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.icon IS '图标名称';


--
-- Name: COLUMN sys_menu.sort_order; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.sort_order IS '排序序号';


--
-- Name: COLUMN sys_menu.visible; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.visible IS '0不显示1显示';


--
-- Name: COLUMN sys_menu.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.status IS '状态';


--
-- Name: COLUMN sys_menu.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.created_at IS '创建时间';


--
-- Name: COLUMN sys_menu.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.created_by IS '创建人';


--
-- Name: COLUMN sys_menu.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.updated_at IS '更新时间';


--
-- Name: COLUMN sys_menu.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.updated_by IS '更新人';


--
-- Name: COLUMN sys_menu.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_menu.deleted_at IS '删除时间';


--
-- Name: sys_menu_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_menu_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_menu_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_menu_id_seq OWNED BY dam_dpm.sys_menu.id;


--
-- Name: sys_notification; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_notification (
    id bigint NOT NULL,
    title character varying(255) NOT NULL,
    content text,
    level character varying(16) DEFAULT 'INFO'::character varying,
    status character varying(16) DEFAULT 'UNREAD'::character varying,
    target_user character varying(128),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    read_at timestamp without time zone,
    tenant_id bigint
);


--
-- Name: sys_notification_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_notification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_notification_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_notification_id_seq OWNED BY dam_dpm.sys_notification.id;


--
-- Name: sys_org; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_org (
    id bigint NOT NULL,
    parent_id bigint,
    org_code character varying(64) NOT NULL,
    org_name character varying(128) NOT NULL,
    org_type character varying(32),
    sort_order integer DEFAULT 0,
    status integer DEFAULT 1,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: sys_org_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_org_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_org_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_org_id_seq OWNED BY dam_dpm.sys_org.id;


--
-- Name: sys_permission; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_permission (
    id bigint NOT NULL,
    permission_code character varying(50) NOT NULL,
    permission_name character varying(100) NOT NULL,
    parent_id bigint,
    type character varying(20) NOT NULL,
    path character varying(200) NOT NULL,
    icon character varying(100),
    sort_order integer,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_permission; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_permission IS '权限表—— 权限点（接口级）定义';


--
-- Name: COLUMN sys_permission.permission_code; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.permission_code IS '权限编码';


--
-- Name: COLUMN sys_permission.permission_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.permission_name IS '权限名称';


--
-- Name: COLUMN sys_permission.parent_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.parent_id IS '父权限ID';


--
-- Name: COLUMN sys_permission.type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.type IS '类型: menu/button/api';


--
-- Name: COLUMN sys_permission.path; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.path IS '路由路径';


--
-- Name: COLUMN sys_permission.icon; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.icon IS '图标';


--
-- Name: COLUMN sys_permission.sort_order; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.sort_order IS '排序序号';


--
-- Name: COLUMN sys_permission.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.status IS '状态';


--
-- Name: COLUMN sys_permission.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.created_at IS '创建时间';


--
-- Name: COLUMN sys_permission.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.created_by IS '创建人';


--
-- Name: COLUMN sys_permission.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.updated_at IS '更新时间';


--
-- Name: COLUMN sys_permission.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.updated_by IS '更新人';


--
-- Name: COLUMN sys_permission.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_permission.deleted_at IS '删除时间';


--
-- Name: sys_permission_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_permission_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_permission_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_permission_id_seq OWNED BY dam_dpm.sys_permission.id;


--
-- Name: sys_role; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_role (
    id bigint NOT NULL,
    role_code character varying(30) NOT NULL,
    role_name character varying(100) NOT NULL,
    description character varying(500),
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_role; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_role IS '角色表—— 角色定义，RBAC 主体之一';


--
-- Name: COLUMN sys_role.role_code; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.role_code IS '角色编码';


--
-- Name: COLUMN sys_role.role_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.role_name IS '角色名称';


--
-- Name: COLUMN sys_role.description; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.description IS '角色描述';


--
-- Name: COLUMN sys_role.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.status IS '状态';


--
-- Name: COLUMN sys_role.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.created_at IS '创建时间';


--
-- Name: COLUMN sys_role.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.created_by IS '创建人';


--
-- Name: COLUMN sys_role.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.updated_at IS '更新时间';


--
-- Name: COLUMN sys_role.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.updated_by IS '更新人';


--
-- Name: COLUMN sys_role.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role.deleted_at IS '删除时间';


--
-- Name: sys_role_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_role_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_role_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_role_id_seq OWNED BY dam_dpm.sys_role.id;


--
-- Name: sys_role_menu; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_role_menu (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    menu_id bigint NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_role_menu; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_role_menu IS '角色菜单关联表—— 角色-菜单关联';


--
-- Name: COLUMN sys_role_menu.role_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.role_id IS '角色ID';


--
-- Name: COLUMN sys_role_menu.menu_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.menu_id IS '菜单ID';


--
-- Name: COLUMN sys_role_menu.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.status IS '状态';


--
-- Name: COLUMN sys_role_menu.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.created_at IS '创建时间';


--
-- Name: COLUMN sys_role_menu.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.created_by IS '创建人';


--
-- Name: COLUMN sys_role_menu.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.updated_at IS '更新时间';


--
-- Name: COLUMN sys_role_menu.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.updated_by IS '更新人';


--
-- Name: COLUMN sys_role_menu.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_menu.deleted_at IS '删除时间';


--
-- Name: sys_role_menu_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_role_menu_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_role_menu_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_role_menu_id_seq OWNED BY dam_dpm.sys_role_menu.id;


--
-- Name: sys_role_permission; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_role_permission (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    permission_id bigint NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_role_permission; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_role_permission IS '角色权限关联表—— 角色-权限关联';


--
-- Name: COLUMN sys_role_permission.role_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.role_id IS '角色ID';


--
-- Name: COLUMN sys_role_permission.permission_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.permission_id IS '权限ID';


--
-- Name: COLUMN sys_role_permission.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.status IS '状态';


--
-- Name: COLUMN sys_role_permission.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.created_at IS '创建时间';


--
-- Name: COLUMN sys_role_permission.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.created_by IS '创建人';


--
-- Name: COLUMN sys_role_permission.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.updated_at IS '更新时间';


--
-- Name: COLUMN sys_role_permission.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.updated_by IS '更新人';


--
-- Name: COLUMN sys_role_permission.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_role_permission.deleted_at IS '删除时间';


--
-- Name: sys_role_permission_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_role_permission_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_role_permission_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_role_permission_id_seq OWNED BY dam_dpm.sys_role_permission.id;


--
-- Name: sys_role_subject_domain; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_role_subject_domain (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    subject_domain_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    created_by character varying(64) DEFAULT 'system'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_by character varying(64) DEFAULT 'system'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_role_subject_domain; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_role_subject_domain IS '角色可查看的资产主题域（未配置的角色默认可见全部）';


--
-- Name: sys_role_subject_domain_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_role_subject_domain_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_role_subject_domain_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_role_subject_domain_id_seq OWNED BY dam_dpm.sys_role_subject_domain.id;


--
-- Name: sys_tenant; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_tenant (
    id bigint NOT NULL,
    code character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    contact_name character varying(128),
    contact_phone character varying(64),
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: sys_tenant_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_tenant_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_tenant_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_tenant_id_seq OWNED BY dam_dpm.sys_tenant.id;


--
-- Name: sys_user; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_user (
    id bigint NOT NULL,
    username character varying(50) NOT NULL,
    password character varying(255) NOT NULL,
    real_name character varying(100),
    email character varying(100),
    phone character varying(20),
    department character varying(100) NOT NULL,
    avatar character varying(255),
    last_login_at timestamp without time zone NOT NULL,
    last_login_ip character varying(20) NOT NULL,
    password_hash character varying(64) NOT NULL,
    salt character varying(32) NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone,
    tenant_id bigint
);


--
-- Name: TABLE sys_user; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_user IS '用户表—— 平台用户（融合现平台密码哈希/盐/最后登录字段）';


--
-- Name: COLUMN sys_user.username; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.username IS '用户名';


--
-- Name: COLUMN sys_user.password; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.password IS '密码(BCrypt加密)';


--
-- Name: COLUMN sys_user.real_name; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.real_name IS '真实姓名';


--
-- Name: COLUMN sys_user.email; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.email IS '邮箱';


--
-- Name: COLUMN sys_user.phone; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.phone IS '手机号';


--
-- Name: COLUMN sys_user.department; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.department IS '所属科室/部门';


--
-- Name: COLUMN sys_user.avatar; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.avatar IS '头像';


--
-- Name: COLUMN sys_user.last_login_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.last_login_at IS '最后登录时间';


--
-- Name: COLUMN sys_user.last_login_ip; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.last_login_ip IS '最后登录IP';


--
-- Name: COLUMN sys_user.password_hash; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.password_hash IS '密码哈希（SHA-256 + 盐，融合自现平台）';


--
-- Name: COLUMN sys_user.salt; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.salt IS '密码盐值（融合自现平台）';


--
-- Name: COLUMN sys_user.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.status IS '状态';


--
-- Name: COLUMN sys_user.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.created_at IS '创建时间';


--
-- Name: COLUMN sys_user.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.created_by IS '创建人';


--
-- Name: COLUMN sys_user.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.updated_at IS '更新时间';


--
-- Name: COLUMN sys_user.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.updated_by IS '更新人';


--
-- Name: COLUMN sys_user.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user.deleted_at IS '删除时间';


--
-- Name: sys_user_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_user_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_user_id_seq OWNED BY dam_dpm.sys_user.id;


--
-- Name: sys_user_role; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.sys_user_role (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    role_id bigint NOT NULL,
    default_role character varying(2) DEFAULT 'Y'::character varying NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE sys_user_role; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.sys_user_role IS '用户角色关联表—— 用户-角色多对多关联';


--
-- Name: COLUMN sys_user_role.user_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.user_id IS '用户ID';


--
-- Name: COLUMN sys_user_role.role_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.role_id IS '角色ID';


--
-- Name: COLUMN sys_user_role.default_role; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.default_role IS '是否默认角色';


--
-- Name: COLUMN sys_user_role.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.status IS '状态';


--
-- Name: COLUMN sys_user_role.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.created_at IS '创建时间';


--
-- Name: COLUMN sys_user_role.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.created_by IS '创建人';


--
-- Name: COLUMN sys_user_role.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.updated_at IS '更新时间';


--
-- Name: COLUMN sys_user_role.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.updated_by IS '更新人';


--
-- Name: COLUMN sys_user_role.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.sys_user_role.deleted_at IS '删除时间';


--
-- Name: sys_user_role_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.sys_user_role_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_user_role_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.sys_user_role_id_seq OWNED BY dam_dpm.sys_user_role.id;


--
-- Name: task_alert; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.task_alert (
    id bigint NOT NULL,
    task_instance_id bigint,
    task_name character varying(128),
    severity character varying(16) DEFAULT 'WARNING'::character varying,
    status character varying(16) DEFAULT 'OPEN'::character varying,
    message character varying(1024),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    resolved_at timestamp without time zone
);


--
-- Name: task_alert_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.task_alert_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: task_alert_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.task_alert_id_seq OWNED BY dam_dpm.task_alert.id;


--
-- Name: task_calendar; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.task_calendar (
    id bigint NOT NULL,
    calendar_code character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    timezone character varying(64) DEFAULT 'Asia/Shanghai'::character varying,
    workdays text,
    status character varying(16) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: task_calendar_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.task_calendar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: task_calendar_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.task_calendar_id_seq OWNED BY dam_dpm.task_calendar.id;


--
-- Name: task_dependency; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.task_dependency (
    id bigint NOT NULL,
    task_id bigint NOT NULL,
    depends_on_task_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: task_dependency_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.task_dependency_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: task_dependency_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.task_dependency_id_seq OWNED BY dam_dpm.task_dependency.id;


--
-- Name: task_instance; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.task_instance (
    id bigint NOT NULL,
    definition_id bigint,
    task_code character varying(128),
    run_no integer,
    status character varying(16) DEFAULT 'PENDING'::character varying,
    trigger_type character varying(32),
    started_at timestamp without time zone,
    finished_at timestamp without time zone,
    error_message text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    source_service character varying(128),
    source_task_code character varying(128),
    source_run_id character varying(128),
    title character varying(255),
    payload text
);


--
-- Name: task_instance_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.task_instance_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: task_instance_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.task_instance_id_seq OWNED BY dam_dpm.task_instance.id;


--
-- Name: task_sla; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.task_sla (
    id bigint NOT NULL,
    task_name character varying(128),
    priority character varying(16) DEFAULT 'NORMAL'::character varying,
    expected_minutes integer DEFAULT 60,
    alert_channel character varying(64),
    enabled boolean DEFAULT true,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: task_sla_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.task_sla_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: task_sla_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.task_sla_id_seq OWNED BY dam_dpm.task_sla.id;


--
-- Name: ticket_comment; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ticket_comment (
    id bigint NOT NULL,
    ticket_id bigint NOT NULL,
    parent_comment_id bigint,
    content text NOT NULL,
    attachments jsonb,
    mentioned_users text[],
    is_internal boolean,
    commenter_id character varying(100) NOT NULL,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE ticket_comment; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.ticket_comment IS '工单评论表—— 工单评论';


--
-- Name: COLUMN ticket_comment.ticket_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.ticket_id IS '工单ID';


--
-- Name: COLUMN ticket_comment.parent_comment_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.parent_comment_id IS '父评论ID';


--
-- Name: COLUMN ticket_comment.content; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.content IS '评论内容';


--
-- Name: COLUMN ticket_comment.attachments; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.attachments IS '附件列表';


--
-- Name: COLUMN ticket_comment.mentioned_users; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.mentioned_users IS '@提及的用户ID列表';


--
-- Name: COLUMN ticket_comment.is_internal; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.is_internal IS '是否内部评论';


--
-- Name: COLUMN ticket_comment.commenter_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.commenter_id IS '评论人ID';


--
-- Name: COLUMN ticket_comment.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.status IS '状态';


--
-- Name: COLUMN ticket_comment.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.created_at IS '创建时间';


--
-- Name: COLUMN ticket_comment.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.created_by IS '创建人';


--
-- Name: COLUMN ticket_comment.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.updated_at IS '更新时间';


--
-- Name: COLUMN ticket_comment.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.updated_by IS '更新人';


--
-- Name: COLUMN ticket_comment.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_comment.deleted_at IS '删除时间';


--
-- Name: ticket_comment_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ticket_comment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ticket_comment_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ticket_comment_id_seq OWNED BY dam_dpm.ticket_comment.id;


--
-- Name: ticket_flow_log; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ticket_flow_log (
    id bigint NOT NULL,
    ticket_id integer NOT NULL,
    from_status character varying(50) NOT NULL,
    to_status character varying(50) NOT NULL,
    operator_id integer NOT NULL,
    operation_type character varying(50) NOT NULL,
    comment character varying(500),
    attachments jsonb,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE ticket_flow_log; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.ticket_flow_log IS '工单状态流转记录表—— 工单状态流转记录';


--
-- Name: COLUMN ticket_flow_log.ticket_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.ticket_id IS '工单ID';


--
-- Name: COLUMN ticket_flow_log.from_status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.from_status IS '变更前状态';


--
-- Name: COLUMN ticket_flow_log.to_status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.to_status IS '变更后状态';


--
-- Name: COLUMN ticket_flow_log.operator_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.operator_id IS '操作人ID';


--
-- Name: COLUMN ticket_flow_log.operation_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.operation_type IS '操作类型';


--
-- Name: COLUMN ticket_flow_log.comment; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.comment IS '备注';


--
-- Name: COLUMN ticket_flow_log.attachments; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.attachments IS '附件';


--
-- Name: COLUMN ticket_flow_log.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.status IS '状态';


--
-- Name: COLUMN ticket_flow_log.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.created_at IS '创建时间';


--
-- Name: COLUMN ticket_flow_log.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.created_by IS '创建人';


--
-- Name: COLUMN ticket_flow_log.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.updated_at IS '更新时间';


--
-- Name: COLUMN ticket_flow_log.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.updated_by IS '更新人';


--
-- Name: COLUMN ticket_flow_log.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_flow_log.deleted_at IS '删除时间';


--
-- Name: ticket_flow_log_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ticket_flow_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ticket_flow_log_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ticket_flow_log_id_seq OWNED BY dam_dpm.ticket_flow_log.id;


--
-- Name: ticket_order; Type: TABLE; Schema: dam_dpm; Owner: -
--

CREATE TABLE dam_dpm.ticket_order (
    id bigint NOT NULL,
    ticket_no character varying(50) NOT NULL,
    ticket_type character varying(50) NOT NULL,
    title character varying(100) NOT NULL,
    description text,
    priority character varying(100) NOT NULL,
    applicant_id integer NOT NULL,
    assignee_id integer,
    related_asset_id integer,
    related_application_id integer,
    expected_complete_time timestamp without time zone,
    actual_complete_time timestamp without time zone,
    status smallint DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by character varying(100) DEFAULT '系统'::character varying NOT NULL,
    deleted_at timestamp without time zone
);


--
-- Name: TABLE ticket_order; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON TABLE dam_dpm.ticket_order IS '工单主表—— 工单主表（数据申请/质量问题/变更申请）';


--
-- Name: COLUMN ticket_order.ticket_no; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.ticket_no IS '工单编号';


--
-- Name: COLUMN ticket_order.ticket_type; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.ticket_type IS '工单类型';


--
-- Name: COLUMN ticket_order.title; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.title IS '工单标题';


--
-- Name: COLUMN ticket_order.description; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.description IS '描述';


--
-- Name: COLUMN ticket_order.priority; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.priority IS '优先级';


--
-- Name: COLUMN ticket_order.applicant_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.applicant_id IS '申请人ID';


--
-- Name: COLUMN ticket_order.assignee_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.assignee_id IS '处理人ID';


--
-- Name: COLUMN ticket_order.related_asset_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.related_asset_id IS '关联资产ID';


--
-- Name: COLUMN ticket_order.related_application_id; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.related_application_id IS '关联申请单ID';


--
-- Name: COLUMN ticket_order.expected_complete_time; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.expected_complete_time IS '期望完成时间';


--
-- Name: COLUMN ticket_order.actual_complete_time; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.actual_complete_time IS '实际完成时间';


--
-- Name: COLUMN ticket_order.status; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.status IS '状态';


--
-- Name: COLUMN ticket_order.created_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.created_at IS '创建时间';


--
-- Name: COLUMN ticket_order.created_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.created_by IS '创建人';


--
-- Name: COLUMN ticket_order.updated_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.updated_at IS '更新时间';


--
-- Name: COLUMN ticket_order.updated_by; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.updated_by IS '更新人';


--
-- Name: COLUMN ticket_order.deleted_at; Type: COMMENT; Schema: dam_dpm; Owner: -
--

COMMENT ON COLUMN dam_dpm.ticket_order.deleted_at IS '删除时间';


--
-- Name: ticket_order_id_seq; Type: SEQUENCE; Schema: dam_dpm; Owner: -
--

CREATE SEQUENCE dam_dpm.ticket_order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ticket_order_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_dpm; Owner: -
--

ALTER SEQUENCE dam_dpm.ticket_order_id_seq OWNED BY dam_dpm.ticket_order.id;


--
-- Name: obs_alert; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_alert (
    id bigint NOT NULL,
    title character varying(255) NOT NULL,
    severity character varying(16) DEFAULT 'WARNING'::character varying,
    status character varying(16) DEFAULT 'OPEN'::character varying,
    source character varying(128),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    resolved_at timestamp without time zone
);


--
-- Name: obs_alert_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_alert_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_alert_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_alert_id_seq OWNED BY dam_obs.obs_alert.id;


--
-- Name: obs_alert_rule; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_alert_rule (
    id bigint NOT NULL,
    name character varying(128) NOT NULL,
    metric_name character varying(128) NOT NULL,
    operator character varying(8) DEFAULT '>'::character varying,
    threshold numeric(18,4) DEFAULT 0,
    severity character varying(16) DEFAULT 'WARNING'::character varying,
    enabled boolean DEFAULT true,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: obs_alert_rule_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_alert_rule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_alert_rule_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_alert_rule_id_seq OWNED BY dam_obs.obs_alert_rule.id;


--
-- Name: obs_log; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_log (
    id bigint NOT NULL,
    service_name character varying(128),
    log_level character varying(16) DEFAULT 'INFO'::character varying,
    message text,
    occurred_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: obs_log_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_log_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_log_id_seq OWNED BY dam_obs.obs_log.id;


--
-- Name: obs_log_offset; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_log_offset (
    service_name character varying(128) NOT NULL,
    file_path character varying(1024) NOT NULL,
    offset_value bigint DEFAULT 0,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: obs_metric; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_metric (
    id bigint NOT NULL,
    metric_name character varying(128) NOT NULL,
    metric_value numeric(18,4) DEFAULT 0,
    unit character varying(32),
    labels character varying(512),
    recorded_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: obs_metric_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_metric_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_metric_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_metric_id_seq OWNED BY dam_obs.obs_metric.id;


--
-- Name: obs_service; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_service (
    id bigint NOT NULL,
    service_name character varying(128) NOT NULL,
    status character varying(16) DEFAULT 'UNKNOWN'::character varying,
    latency_ms integer DEFAULT 0,
    error_rate numeric(8,4) DEFAULT 0,
    last_check_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: obs_service_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_service_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_service_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_service_id_seq OWNED BY dam_obs.obs_service.id;


--
-- Name: obs_task_run; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_task_run (
    id bigint NOT NULL,
    task_name character varying(128) NOT NULL,
    status character varying(16) DEFAULT 'UNKNOWN'::character varying,
    started_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    finished_at timestamp without time zone,
    duration_ms bigint DEFAULT 0,
    message text,
    source_task_id character varying(128)
);


--
-- Name: obs_task_run_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_task_run_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_task_run_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_task_run_id_seq OWNED BY dam_obs.obs_task_run.id;


--
-- Name: obs_trace; Type: TABLE; Schema: dam_obs; Owner: -
--

CREATE TABLE dam_obs.obs_trace (
    id bigint NOT NULL,
    trace_id character varying(64) NOT NULL,
    service_name character varying(128),
    span_name character varying(128),
    status character varying(16) DEFAULT 'UNKNOWN'::character varying,
    duration_ms bigint DEFAULT 0,
    started_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    parent_span_id character varying(128),
    span_id character varying(128)
);


--
-- Name: obs_trace_id_seq; Type: SEQUENCE; Schema: dam_obs; Owner: -
--

CREATE SEQUENCE dam_obs.obs_trace_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: obs_trace_id_seq; Type: SEQUENCE OWNED BY; Schema: dam_obs; Owner: -
--

ALTER SEQUENCE dam_obs.obs_trace_id_seq OWNED BY dam_obs.obs_trace.id;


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
-- Name: ops_alert id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_alert ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ops_alert_id_seq'::regclass);


--
-- Name: ops_cost id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_cost ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ops_cost_id_seq'::regclass);


--
-- Name: ops_oncall id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_oncall ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ops_oncall_id_seq'::regclass);


--
-- Name: sched_job id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sched_job ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sched_job_id_seq'::regclass);


--
-- Name: sched_job_log id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sched_job_log ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sched_job_log_id_seq'::regclass);


--
-- Name: schedule_backfill id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_backfill ALTER COLUMN id SET DEFAULT nextval('dam_dpm.schedule_backfill_id_seq'::regclass);


--
-- Name: schedule_calendar id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_calendar ALTER COLUMN id SET DEFAULT nextval('dam_dpm.schedule_calendar_id_seq'::regclass);


--
-- Name: schedule_resource_group id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_resource_group ALTER COLUMN id SET DEFAULT nextval('dam_dpm.schedule_resource_group_id_seq'::regclass);


--
-- Name: schedule_sla id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_sla ALTER COLUMN id SET DEFAULT nextval('dam_dpm.schedule_sla_id_seq'::regclass);


--
-- Name: sys_audit_log id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_audit_log ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_audit_log_id_seq'::regclass);


--
-- Name: sys_config id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_config ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_config_id_seq'::regclass);


--
-- Name: sys_dict_data id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_dict_data ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_dict_data_id_seq'::regclass);


--
-- Name: sys_dict_type id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_dict_type ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_dict_type_id_seq'::regclass);


--
-- Name: sys_menu id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_menu ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_menu_id_seq'::regclass);


--
-- Name: sys_notification id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_notification ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_notification_id_seq'::regclass);


--
-- Name: sys_org id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_org ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_org_id_seq'::regclass);


--
-- Name: sys_permission id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_permission ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_permission_id_seq'::regclass);


--
-- Name: sys_role id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_role_id_seq'::regclass);


--
-- Name: sys_role_menu id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_menu ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_role_menu_id_seq'::regclass);


--
-- Name: sys_role_permission id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_permission ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_role_permission_id_seq'::regclass);


--
-- Name: sys_role_subject_domain id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_subject_domain ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_role_subject_domain_id_seq'::regclass);


--
-- Name: sys_tenant id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_tenant ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_tenant_id_seq'::regclass);


--
-- Name: sys_user id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_user ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_user_id_seq'::regclass);


--
-- Name: sys_user_role id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_user_role ALTER COLUMN id SET DEFAULT nextval('dam_dpm.sys_user_role_id_seq'::regclass);


--
-- Name: task_alert id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_alert ALTER COLUMN id SET DEFAULT nextval('dam_dpm.task_alert_id_seq'::regclass);


--
-- Name: task_calendar id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_calendar ALTER COLUMN id SET DEFAULT nextval('dam_dpm.task_calendar_id_seq'::regclass);


--
-- Name: task_dependency id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_dependency ALTER COLUMN id SET DEFAULT nextval('dam_dpm.task_dependency_id_seq'::regclass);


--
-- Name: task_instance id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_instance ALTER COLUMN id SET DEFAULT nextval('dam_dpm.task_instance_id_seq'::regclass);


--
-- Name: task_sla id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_sla ALTER COLUMN id SET DEFAULT nextval('dam_dpm.task_sla_id_seq'::regclass);


--
-- Name: ticket_comment id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_comment ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ticket_comment_id_seq'::regclass);


--
-- Name: ticket_flow_log id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_flow_log ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ticket_flow_log_id_seq'::regclass);


--
-- Name: ticket_order id; Type: DEFAULT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_order ALTER COLUMN id SET DEFAULT nextval('dam_dpm.ticket_order_id_seq'::regclass);


--
-- Name: obs_alert id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_alert ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_alert_id_seq'::regclass);


--
-- Name: obs_alert_rule id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_alert_rule ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_alert_rule_id_seq'::regclass);


--
-- Name: obs_log id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_log ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_log_id_seq'::regclass);


--
-- Name: obs_metric id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_metric ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_metric_id_seq'::regclass);


--
-- Name: obs_service id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_service ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_service_id_seq'::regclass);


--
-- Name: obs_task_run id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_task_run ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_task_run_id_seq'::regclass);


--
-- Name: obs_trace id; Type: DEFAULT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_trace ALTER COLUMN id SET DEFAULT nextval('dam_obs.obs_trace_id_seq'::regclass);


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
-- Name: ops_alert ops_alert_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_alert
    ADD CONSTRAINT ops_alert_pkey PRIMARY KEY (id);


--
-- Name: ops_cost ops_cost_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_cost
    ADD CONSTRAINT ops_cost_pkey PRIMARY KEY (id);


--
-- Name: ops_oncall ops_oncall_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ops_oncall
    ADD CONSTRAINT ops_oncall_pkey PRIMARY KEY (id);


--
-- Name: sched_job_log sched_job_log_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sched_job_log
    ADD CONSTRAINT sched_job_log_pkey PRIMARY KEY (id);


--
-- Name: sched_job sched_job_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sched_job
    ADD CONSTRAINT sched_job_pkey PRIMARY KEY (id);


--
-- Name: schedule_backfill schedule_backfill_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_backfill
    ADD CONSTRAINT schedule_backfill_pkey PRIMARY KEY (id);


--
-- Name: schedule_calendar schedule_calendar_calendar_code_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_calendar
    ADD CONSTRAINT schedule_calendar_calendar_code_key UNIQUE (calendar_code);


--
-- Name: schedule_calendar schedule_calendar_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_calendar
    ADD CONSTRAINT schedule_calendar_pkey PRIMARY KEY (id);


--
-- Name: schedule_resource_group schedule_resource_group_code_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_resource_group
    ADD CONSTRAINT schedule_resource_group_code_key UNIQUE (code);


--
-- Name: schedule_resource_group schedule_resource_group_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_resource_group
    ADD CONSTRAINT schedule_resource_group_pkey PRIMARY KEY (id);


--
-- Name: schedule_sla schedule_sla_job_id_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_sla
    ADD CONSTRAINT schedule_sla_job_id_key UNIQUE (job_id);


--
-- Name: schedule_sla schedule_sla_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.schedule_sla
    ADD CONSTRAINT schedule_sla_pkey PRIMARY KEY (id);


--
-- Name: sys_audit_log sys_audit_log_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_audit_log
    ADD CONSTRAINT sys_audit_log_pkey PRIMARY KEY (id);


--
-- Name: sys_config sys_config_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_config
    ADD CONSTRAINT sys_config_pkey PRIMARY KEY (id);


--
-- Name: sys_dict_data sys_dict_data_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_dict_data
    ADD CONSTRAINT sys_dict_data_pkey PRIMARY KEY (id);


--
-- Name: sys_dict_type sys_dict_type_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_dict_type
    ADD CONSTRAINT sys_dict_type_pkey PRIMARY KEY (id);


--
-- Name: sys_menu sys_menu_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_menu
    ADD CONSTRAINT sys_menu_pkey PRIMARY KEY (id);


--
-- Name: sys_notification sys_notification_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_notification
    ADD CONSTRAINT sys_notification_pkey PRIMARY KEY (id);


--
-- Name: sys_org sys_org_org_code_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_org
    ADD CONSTRAINT sys_org_org_code_key UNIQUE (org_code);


--
-- Name: sys_org sys_org_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_org
    ADD CONSTRAINT sys_org_pkey PRIMARY KEY (id);


--
-- Name: sys_permission sys_permission_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_permission
    ADD CONSTRAINT sys_permission_pkey PRIMARY KEY (id);


--
-- Name: sys_role_menu sys_role_menu_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_menu
    ADD CONSTRAINT sys_role_menu_pkey PRIMARY KEY (id);


--
-- Name: sys_role_permission sys_role_permission_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_permission
    ADD CONSTRAINT sys_role_permission_pkey PRIMARY KEY (id);


--
-- Name: sys_role sys_role_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role
    ADD CONSTRAINT sys_role_pkey PRIMARY KEY (id);


--
-- Name: sys_role_subject_domain sys_role_subject_domain_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_role_subject_domain
    ADD CONSTRAINT sys_role_subject_domain_pkey PRIMARY KEY (id);


--
-- Name: sys_tenant sys_tenant_code_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_tenant
    ADD CONSTRAINT sys_tenant_code_key UNIQUE (code);


--
-- Name: sys_tenant sys_tenant_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_tenant
    ADD CONSTRAINT sys_tenant_pkey PRIMARY KEY (id);


--
-- Name: sys_user sys_user_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_user
    ADD CONSTRAINT sys_user_pkey PRIMARY KEY (id);


--
-- Name: sys_user_role sys_user_role_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sys_user_role
    ADD CONSTRAINT sys_user_role_pkey PRIMARY KEY (id);


--
-- Name: task_alert task_alert_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_alert
    ADD CONSTRAINT task_alert_pkey PRIMARY KEY (id);


--
-- Name: task_calendar task_calendar_calendar_code_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_calendar
    ADD CONSTRAINT task_calendar_calendar_code_key UNIQUE (calendar_code);


--
-- Name: task_calendar task_calendar_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_calendar
    ADD CONSTRAINT task_calendar_pkey PRIMARY KEY (id);


--
-- Name: task_dependency task_dependency_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_dependency
    ADD CONSTRAINT task_dependency_pkey PRIMARY KEY (id);


--
-- Name: task_dependency task_dependency_task_id_depends_on_task_id_key; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_dependency
    ADD CONSTRAINT task_dependency_task_id_depends_on_task_id_key UNIQUE (task_id, depends_on_task_id);


--
-- Name: task_instance task_instance_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_instance
    ADD CONSTRAINT task_instance_pkey PRIMARY KEY (id);


--
-- Name: task_sla task_sla_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.task_sla
    ADD CONSTRAINT task_sla_pkey PRIMARY KEY (id);


--
-- Name: ticket_comment ticket_comment_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_comment
    ADD CONSTRAINT ticket_comment_pkey PRIMARY KEY (id);


--
-- Name: ticket_flow_log ticket_flow_log_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_flow_log
    ADD CONSTRAINT ticket_flow_log_pkey PRIMARY KEY (id);


--
-- Name: ticket_order ticket_order_pkey; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.ticket_order
    ADD CONSTRAINT ticket_order_pkey PRIMARY KEY (id);


--
-- Name: sched_job uq_sched_job_job_code; Type: CONSTRAINT; Schema: dam_dpm; Owner: -
--

ALTER TABLE ONLY dam_dpm.sched_job
    ADD CONSTRAINT uq_sched_job_job_code UNIQUE (job_code);


--
-- Name: obs_alert obs_alert_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_alert
    ADD CONSTRAINT obs_alert_pkey PRIMARY KEY (id);


--
-- Name: obs_alert_rule obs_alert_rule_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_alert_rule
    ADD CONSTRAINT obs_alert_rule_pkey PRIMARY KEY (id);


--
-- Name: obs_log_offset obs_log_offset_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_log_offset
    ADD CONSTRAINT obs_log_offset_pkey PRIMARY KEY (service_name, file_path);


--
-- Name: obs_log obs_log_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_log
    ADD CONSTRAINT obs_log_pkey PRIMARY KEY (id);


--
-- Name: obs_metric obs_metric_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_metric
    ADD CONSTRAINT obs_metric_pkey PRIMARY KEY (id);


--
-- Name: obs_service obs_service_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_service
    ADD CONSTRAINT obs_service_pkey PRIMARY KEY (id);


--
-- Name: obs_task_run obs_task_run_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_task_run
    ADD CONSTRAINT obs_task_run_pkey PRIMARY KEY (id);


--
-- Name: obs_trace obs_trace_pkey; Type: CONSTRAINT; Schema: dam_obs; Owner: -
--

ALTER TABLE ONLY dam_obs.obs_trace
    ADD CONSTRAINT obs_trace_pkey PRIMARY KEY (id);


--
-- Name: idx_model_usage_created; Type: INDEX; Schema: dam_ai; Owner: -
--

CREATE INDEX idx_model_usage_created ON dam_ai.model_usage USING btree (created_at);


--
-- Name: idx_backfill_status; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_backfill_status ON dam_dpm.schedule_backfill USING btree (status);


--
-- Name: idx_notification_status; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_notification_status ON dam_dpm.sys_notification USING btree (status);


--
-- Name: idx_notification_tenant; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_notification_tenant ON dam_dpm.sys_notification USING btree (tenant_id);


--
-- Name: idx_ops_alert_status; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_ops_alert_status ON dam_dpm.ops_alert USING btree (status);


--
-- Name: idx_sched_job_log_job_id; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sched_job_log_job_id ON dam_dpm.sched_job_log USING btree (job_id);


--
-- Name: idx_sched_job_log_started_at; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sched_job_log_started_at ON dam_dpm.sched_job_log USING btree (started_at);


--
-- Name: idx_sys_audit_log_target_id; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sys_audit_log_target_id ON dam_dpm.sys_audit_log USING btree (target_id);


--
-- Name: idx_sys_audit_log_target_type; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sys_audit_log_target_type ON dam_dpm.sys_audit_log USING btree (target_type);


--
-- Name: idx_sys_menu_parent; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sys_menu_parent ON dam_dpm.sys_menu USING btree (parent_id);


--
-- Name: idx_sys_menu_path; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_sys_menu_path ON dam_dpm.sys_menu USING btree (path);


--
-- Name: idx_task_alert_status; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_task_alert_status ON dam_dpm.task_alert USING btree (status);


--
-- Name: idx_ticket_order_related_application_id; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_ticket_order_related_application_id ON dam_dpm.ticket_order USING btree (related_application_id);


--
-- Name: idx_ticket_order_related_asset_id; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE INDEX idx_ticket_order_related_asset_id ON dam_dpm.ticket_order USING btree (related_asset_id);


--
-- Name: uk_role_subject_domain; Type: INDEX; Schema: dam_dpm; Owner: -
--

CREATE UNIQUE INDEX uk_role_subject_domain ON dam_dpm.sys_role_subject_domain USING btree (role_id, subject_domain_id) WHERE (deleted_at IS NULL);


--
-- Name: idx_obs_alert_status; Type: INDEX; Schema: dam_obs; Owner: -
--

CREATE INDEX idx_obs_alert_status ON dam_obs.obs_alert USING btree (status);


--
-- Name: idx_obs_log_time; Type: INDEX; Schema: dam_obs; Owner: -
--

CREATE INDEX idx_obs_log_time ON dam_obs.obs_log USING btree (occurred_at);


--
-- Name: uk_obs_task_source; Type: INDEX; Schema: dam_obs; Owner: -
--

CREATE UNIQUE INDEX uk_obs_task_source ON dam_obs.obs_task_run USING btree (source_task_id) WHERE (source_task_id IS NOT NULL);


--
-- PostgreSQL database dump complete
--

