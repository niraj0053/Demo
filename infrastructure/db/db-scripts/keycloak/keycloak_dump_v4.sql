--
-- PostgreSQL database dump
--

-- Dumped from database version 15.7 (Debian 15.7-1.pgdg120+1)
-- Dumped by pg_dump version 15.13 (Ubuntu 15.13-1.pgdg22.04+1)

-- Started on 2025-07-09 14:18:19 IST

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
-- TOC entry 4242 (class 1262 OID 17081)
-- Name: keycloak; Type: DATABASE; Schema: -; Owner: iwallet
--

CREATE DATABASE keycloak WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


ALTER DATABASE keycloak OWNER TO iwallet;

\connect keycloak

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

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 214 (class 1259 OID 17082)
-- Name: admin_event_entity; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.admin_event_entity (
    id character varying(36) NOT NULL,
    admin_event_time bigint,
    realm_id character varying(255),
    operation_type character varying(255),
    auth_realm_id character varying(255),
    auth_client_id character varying(255),
    auth_user_id character varying(255),
    ip_address character varying(255),
    resource_path character varying(2550),
    representation text,
    error character varying(255),
    resource_type character varying(64)
);


ALTER TABLE public.admin_event_entity OWNER TO iwallet;

--
-- TOC entry 215 (class 1259 OID 17087)
-- Name: associated_policy; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.associated_policy (
    policy_id character varying(36) NOT NULL,
    associated_policy_id character varying(36) NOT NULL
);


ALTER TABLE public.associated_policy OWNER TO iwallet;

--
-- TOC entry 216 (class 1259 OID 17090)
-- Name: authentication_execution; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.authentication_execution (
    id character varying(36) NOT NULL,
    alias character varying(255),
    authenticator character varying(36),
    realm_id character varying(36),
    flow_id character varying(36),
    requirement integer,
    priority integer,
    authenticator_flow boolean DEFAULT false NOT NULL,
    auth_flow_id character varying(36),
    auth_config character varying(36)
);


ALTER TABLE public.authentication_execution OWNER TO iwallet;

--
-- TOC entry 217 (class 1259 OID 17094)
-- Name: authentication_flow; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.authentication_flow (
    id character varying(36) NOT NULL,
    alias character varying(255),
    description character varying(255),
    realm_id character varying(36),
    provider_id character varying(36) DEFAULT 'basic-flow'::character varying NOT NULL,
    top_level boolean DEFAULT false NOT NULL,
    built_in boolean DEFAULT false NOT NULL
);


ALTER TABLE public.authentication_flow OWNER TO iwallet;

--
-- TOC entry 218 (class 1259 OID 17102)
-- Name: authenticator_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.authenticator_config (
    id character varying(36) NOT NULL,
    alias character varying(255),
    realm_id character varying(36)
);


ALTER TABLE public.authenticator_config OWNER TO iwallet;

--
-- TOC entry 219 (class 1259 OID 17105)
-- Name: authenticator_config_entry; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.authenticator_config_entry (
    authenticator_id character varying(36) NOT NULL,
    value text,
    name character varying(255) NOT NULL
);


ALTER TABLE public.authenticator_config_entry OWNER TO iwallet;

--
-- TOC entry 220 (class 1259 OID 17110)
-- Name: broker_link; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.broker_link (
    identity_provider character varying(255) NOT NULL,
    storage_provider_id character varying(255),
    realm_id character varying(36) NOT NULL,
    broker_user_id character varying(255),
    broker_username character varying(255),
    token text,
    user_id character varying(255) NOT NULL
);


ALTER TABLE public.broker_link OWNER TO iwallet;

--
-- TOC entry 221 (class 1259 OID 17115)
-- Name: client; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client (
    id character varying(36) NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    full_scope_allowed boolean DEFAULT false NOT NULL,
    client_id character varying(255),
    not_before integer,
    public_client boolean DEFAULT false NOT NULL,
    secret character varying(255),
    base_url character varying(255),
    bearer_only boolean DEFAULT false NOT NULL,
    management_url character varying(255),
    surrogate_auth_required boolean DEFAULT false NOT NULL,
    realm_id character varying(36),
    protocol character varying(255),
    node_rereg_timeout integer DEFAULT 0,
    frontchannel_logout boolean DEFAULT false NOT NULL,
    consent_required boolean DEFAULT false NOT NULL,
    name character varying(255),
    service_accounts_enabled boolean DEFAULT false NOT NULL,
    client_authenticator_type character varying(255),
    root_url character varying(255),
    description character varying(255),
    registration_token character varying(255),
    standard_flow_enabled boolean DEFAULT true NOT NULL,
    implicit_flow_enabled boolean DEFAULT false NOT NULL,
    direct_access_grants_enabled boolean DEFAULT false NOT NULL,
    always_display_in_console boolean DEFAULT false NOT NULL
);


ALTER TABLE public.client OWNER TO iwallet;

--
-- TOC entry 222 (class 1259 OID 17133)
-- Name: client_attributes; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_attributes (
    client_id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    value text
);


ALTER TABLE public.client_attributes OWNER TO iwallet;

--
-- TOC entry 223 (class 1259 OID 17138)
-- Name: client_auth_flow_bindings; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_auth_flow_bindings (
    client_id character varying(36) NOT NULL,
    flow_id character varying(36),
    binding_name character varying(255) NOT NULL
);


ALTER TABLE public.client_auth_flow_bindings OWNER TO iwallet;

--
-- TOC entry 224 (class 1259 OID 17141)
-- Name: client_initial_access; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_initial_access (
    id character varying(36) NOT NULL,
    realm_id character varying(36) NOT NULL,
    "timestamp" integer,
    expiration integer,
    count integer,
    remaining_count integer
);


ALTER TABLE public.client_initial_access OWNER TO iwallet;

--
-- TOC entry 225 (class 1259 OID 17144)
-- Name: client_node_registrations; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_node_registrations (
    client_id character varying(36) NOT NULL,
    value integer,
    name character varying(255) NOT NULL
);


ALTER TABLE public.client_node_registrations OWNER TO iwallet;

--
-- TOC entry 226 (class 1259 OID 17147)
-- Name: client_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_scope (
    id character varying(36) NOT NULL,
    name character varying(255),
    realm_id character varying(36),
    description character varying(255),
    protocol character varying(255)
);


ALTER TABLE public.client_scope OWNER TO iwallet;

--
-- TOC entry 227 (class 1259 OID 17152)
-- Name: client_scope_attributes; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_scope_attributes (
    scope_id character varying(36) NOT NULL,
    value character varying(2048),
    name character varying(255) NOT NULL
);


ALTER TABLE public.client_scope_attributes OWNER TO iwallet;

--
-- TOC entry 228 (class 1259 OID 17157)
-- Name: client_scope_client; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_scope_client (
    client_id character varying(255) NOT NULL,
    scope_id character varying(255) NOT NULL,
    default_scope boolean DEFAULT false NOT NULL
);


ALTER TABLE public.client_scope_client OWNER TO iwallet;

--
-- TOC entry 229 (class 1259 OID 17163)
-- Name: client_scope_role_mapping; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_scope_role_mapping (
    scope_id character varying(36) NOT NULL,
    role_id character varying(36) NOT NULL
);


ALTER TABLE public.client_scope_role_mapping OWNER TO iwallet;

--
-- TOC entry 230 (class 1259 OID 17166)
-- Name: client_session; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_session (
    id character varying(36) NOT NULL,
    client_id character varying(36),
    redirect_uri character varying(255),
    state character varying(255),
    "timestamp" integer,
    session_id character varying(36),
    auth_method character varying(255),
    realm_id character varying(255),
    auth_user_id character varying(36),
    current_action character varying(36)
);


ALTER TABLE public.client_session OWNER TO iwallet;

--
-- TOC entry 231 (class 1259 OID 17171)
-- Name: client_session_auth_status; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_session_auth_status (
    authenticator character varying(36) NOT NULL,
    status integer,
    client_session character varying(36) NOT NULL
);


ALTER TABLE public.client_session_auth_status OWNER TO iwallet;

--
-- TOC entry 232 (class 1259 OID 17174)
-- Name: client_session_note; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_session_note (
    name character varying(255) NOT NULL,
    value character varying(255),
    client_session character varying(36) NOT NULL
);


ALTER TABLE public.client_session_note OWNER TO iwallet;

--
-- TOC entry 233 (class 1259 OID 17179)
-- Name: client_session_prot_mapper; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_session_prot_mapper (
    protocol_mapper_id character varying(36) NOT NULL,
    client_session character varying(36) NOT NULL
);


ALTER TABLE public.client_session_prot_mapper OWNER TO iwallet;

--
-- TOC entry 234 (class 1259 OID 17182)
-- Name: client_session_role; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_session_role (
    role_id character varying(255) NOT NULL,
    client_session character varying(36) NOT NULL
);


ALTER TABLE public.client_session_role OWNER TO iwallet;

--
-- TOC entry 235 (class 1259 OID 17185)
-- Name: client_user_session_note; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.client_user_session_note (
    name character varying(255) NOT NULL,
    value character varying(2048),
    client_session character varying(36) NOT NULL
);


ALTER TABLE public.client_user_session_note OWNER TO iwallet;

--
-- TOC entry 236 (class 1259 OID 17190)
-- Name: component; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.component (
    id character varying(36) NOT NULL,
    name character varying(255),
    parent_id character varying(36),
    provider_id character varying(36),
    provider_type character varying(255),
    realm_id character varying(36),
    sub_type character varying(255)
);


ALTER TABLE public.component OWNER TO iwallet;

--
-- TOC entry 237 (class 1259 OID 17195)
-- Name: component_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.component_config (
    id character varying(36) NOT NULL,
    component_id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    value character varying(4000)
);


ALTER TABLE public.component_config OWNER TO iwallet;

--
-- TOC entry 238 (class 1259 OID 17200)
-- Name: composite_role; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.composite_role (
    composite character varying(36) NOT NULL,
    child_role character varying(36) NOT NULL
);


ALTER TABLE public.composite_role OWNER TO iwallet;

--
-- TOC entry 239 (class 1259 OID 17203)
-- Name: credential; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.credential (
    id character varying(36) NOT NULL,
    salt bytea,
    type character varying(255),
    user_id character varying(36),
    created_date bigint,
    user_label character varying(255),
    secret_data text,
    credential_data text,
    priority integer
);


ALTER TABLE public.credential OWNER TO iwallet;

--
-- TOC entry 240 (class 1259 OID 17208)
-- Name: databasechangelog; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.databasechangelog (
    id character varying(255) NOT NULL,
    author character varying(255) NOT NULL,
    filename character varying(255) NOT NULL,
    dateexecuted timestamp without time zone NOT NULL,
    orderexecuted integer NOT NULL,
    exectype character varying(10) NOT NULL,
    md5sum character varying(35),
    description character varying(255),
    comments character varying(255),
    tag character varying(255),
    liquibase character varying(20),
    contexts character varying(255),
    labels character varying(255),
    deployment_id character varying(10)
);


ALTER TABLE public.databasechangelog OWNER TO iwallet;

--
-- TOC entry 241 (class 1259 OID 17213)
-- Name: databasechangeloglock; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.databasechangeloglock (
    id integer NOT NULL,
    locked boolean NOT NULL,
    lockgranted timestamp without time zone,
    lockedby character varying(255)
);


ALTER TABLE public.databasechangeloglock OWNER TO iwallet;

--
-- TOC entry 242 (class 1259 OID 17216)
-- Name: default_client_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.default_client_scope (
    realm_id character varying(36) NOT NULL,
    scope_id character varying(36) NOT NULL,
    default_scope boolean DEFAULT false NOT NULL
);


ALTER TABLE public.default_client_scope OWNER TO iwallet;

--
-- TOC entry 243 (class 1259 OID 17220)
-- Name: event_entity; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.event_entity (
    id character varying(36) NOT NULL,
    client_id character varying(255),
    details_json character varying(2550),
    error character varying(255),
    ip_address character varying(255),
    realm_id character varying(255),
    session_id character varying(255),
    event_time bigint,
    type character varying(255),
    user_id character varying(255)
);


ALTER TABLE public.event_entity OWNER TO iwallet;

--
-- TOC entry 244 (class 1259 OID 17225)
-- Name: fed_user_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_attribute (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36),
    value character varying(2024)
);


ALTER TABLE public.fed_user_attribute OWNER TO iwallet;

--
-- TOC entry 245 (class 1259 OID 17230)
-- Name: fed_user_consent; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_consent (
    id character varying(36) NOT NULL,
    client_id character varying(255),
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36),
    created_date bigint,
    last_updated_date bigint,
    client_storage_provider character varying(36),
    external_client_id character varying(255)
);


ALTER TABLE public.fed_user_consent OWNER TO iwallet;

--
-- TOC entry 246 (class 1259 OID 17235)
-- Name: fed_user_consent_cl_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_consent_cl_scope (
    user_consent_id character varying(36) NOT NULL,
    scope_id character varying(36) NOT NULL
);


ALTER TABLE public.fed_user_consent_cl_scope OWNER TO iwallet;

--
-- TOC entry 247 (class 1259 OID 17238)
-- Name: fed_user_credential; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_credential (
    id character varying(36) NOT NULL,
    salt bytea,
    type character varying(255),
    created_date bigint,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36),
    user_label character varying(255),
    secret_data text,
    credential_data text,
    priority integer
);


ALTER TABLE public.fed_user_credential OWNER TO iwallet;

--
-- TOC entry 248 (class 1259 OID 17243)
-- Name: fed_user_group_membership; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_group_membership (
    group_id character varying(36) NOT NULL,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36)
);


ALTER TABLE public.fed_user_group_membership OWNER TO iwallet;

--
-- TOC entry 249 (class 1259 OID 17246)
-- Name: fed_user_required_action; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_required_action (
    required_action character varying(255) DEFAULT ' '::character varying NOT NULL,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36)
);


ALTER TABLE public.fed_user_required_action OWNER TO iwallet;

--
-- TOC entry 250 (class 1259 OID 17252)
-- Name: fed_user_role_mapping; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.fed_user_role_mapping (
    role_id character varying(36) NOT NULL,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    storage_provider_id character varying(36)
);


ALTER TABLE public.fed_user_role_mapping OWNER TO iwallet;

--
-- TOC entry 251 (class 1259 OID 17255)
-- Name: federated_identity; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.federated_identity (
    identity_provider character varying(255) NOT NULL,
    realm_id character varying(36),
    federated_user_id character varying(255),
    federated_username character varying(255),
    token text,
    user_id character varying(36) NOT NULL
);


ALTER TABLE public.federated_identity OWNER TO iwallet;

--
-- TOC entry 252 (class 1259 OID 17260)
-- Name: federated_user; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.federated_user (
    id character varying(255) NOT NULL,
    storage_provider_id character varying(255),
    realm_id character varying(36) NOT NULL
);


ALTER TABLE public.federated_user OWNER TO iwallet;

--
-- TOC entry 253 (class 1259 OID 17265)
-- Name: group_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.group_attribute (
    id character varying(36) DEFAULT 'sybase-needs-something-here'::character varying NOT NULL,
    name character varying(255) NOT NULL,
    value character varying(255),
    group_id character varying(36) NOT NULL
);


ALTER TABLE public.group_attribute OWNER TO iwallet;

--
-- TOC entry 254 (class 1259 OID 17271)
-- Name: group_role_mapping; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.group_role_mapping (
    role_id character varying(36) NOT NULL,
    group_id character varying(36) NOT NULL
);


ALTER TABLE public.group_role_mapping OWNER TO iwallet;

--
-- TOC entry 255 (class 1259 OID 17274)
-- Name: identity_provider; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.identity_provider (
    internal_id character varying(36) NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    provider_alias character varying(255),
    provider_id character varying(255),
    store_token boolean DEFAULT false NOT NULL,
    authenticate_by_default boolean DEFAULT false NOT NULL,
    realm_id character varying(36),
    add_token_role boolean DEFAULT true NOT NULL,
    trust_email boolean DEFAULT false NOT NULL,
    first_broker_login_flow_id character varying(36),
    post_broker_login_flow_id character varying(36),
    provider_display_name character varying(255),
    link_only boolean DEFAULT false NOT NULL
);


ALTER TABLE public.identity_provider OWNER TO iwallet;

--
-- TOC entry 256 (class 1259 OID 17285)
-- Name: identity_provider_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.identity_provider_config (
    identity_provider_id character varying(36) NOT NULL,
    value text,
    name character varying(255) NOT NULL
);


ALTER TABLE public.identity_provider_config OWNER TO iwallet;

--
-- TOC entry 257 (class 1259 OID 17290)
-- Name: identity_provider_mapper; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.identity_provider_mapper (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    idp_alias character varying(255) NOT NULL,
    idp_mapper_name character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL
);


ALTER TABLE public.identity_provider_mapper OWNER TO iwallet;

--
-- TOC entry 258 (class 1259 OID 17295)
-- Name: idp_mapper_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.idp_mapper_config (
    idp_mapper_id character varying(36) NOT NULL,
    value text,
    name character varying(255) NOT NULL
);


ALTER TABLE public.idp_mapper_config OWNER TO iwallet;

--
-- TOC entry 259 (class 1259 OID 17300)
-- Name: keycloak_group; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.keycloak_group (
    id character varying(36) NOT NULL,
    name character varying(255),
    parent_group character varying(36) NOT NULL,
    realm_id character varying(36)
);


ALTER TABLE public.keycloak_group OWNER TO iwallet;

--
-- TOC entry 260 (class 1259 OID 17303)
-- Name: keycloak_role; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.keycloak_role (
    id character varying(36) NOT NULL,
    client_realm_constraint character varying(255),
    client_role boolean DEFAULT false NOT NULL,
    description character varying(255),
    name character varying(255),
    realm_id character varying(255),
    client character varying(36),
    realm character varying(36)
);


ALTER TABLE public.keycloak_role OWNER TO iwallet;

--
-- TOC entry 261 (class 1259 OID 17309)
-- Name: migration_model; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.migration_model (
    id character varying(36) NOT NULL,
    version character varying(36),
    update_time bigint DEFAULT 0 NOT NULL
);


ALTER TABLE public.migration_model OWNER TO iwallet;

--
-- TOC entry 262 (class 1259 OID 17313)
-- Name: offline_client_session; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.offline_client_session (
    user_session_id character varying(36) NOT NULL,
    client_id character varying(255) NOT NULL,
    offline_flag character varying(4) NOT NULL,
    "timestamp" integer,
    data text,
    client_storage_provider character varying(36) DEFAULT 'local'::character varying NOT NULL,
    external_client_id character varying(255) DEFAULT 'local'::character varying NOT NULL
);


ALTER TABLE public.offline_client_session OWNER TO iwallet;

--
-- TOC entry 263 (class 1259 OID 17320)
-- Name: offline_user_session; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.offline_user_session (
    user_session_id character varying(36) NOT NULL,
    user_id character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    created_on integer NOT NULL,
    offline_flag character varying(4) NOT NULL,
    data text,
    last_session_refresh integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.offline_user_session OWNER TO iwallet;

--
-- TOC entry 264 (class 1259 OID 17326)
-- Name: policy_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.policy_config (
    policy_id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    value text
);


ALTER TABLE public.policy_config OWNER TO iwallet;

--
-- TOC entry 265 (class 1259 OID 17331)
-- Name: protocol_mapper; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.protocol_mapper (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    protocol character varying(255) NOT NULL,
    protocol_mapper_name character varying(255) NOT NULL,
    client_id character varying(36),
    client_scope_id character varying(36)
);


ALTER TABLE public.protocol_mapper OWNER TO iwallet;

--
-- TOC entry 266 (class 1259 OID 17336)
-- Name: protocol_mapper_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.protocol_mapper_config (
    protocol_mapper_id character varying(36) NOT NULL,
    value text,
    name character varying(255) NOT NULL
);


ALTER TABLE public.protocol_mapper_config OWNER TO iwallet;

--
-- TOC entry 267 (class 1259 OID 17341)
-- Name: realm; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm (
    id character varying(36) NOT NULL,
    access_code_lifespan integer,
    user_action_lifespan integer,
    access_token_lifespan integer,
    account_theme character varying(255),
    admin_theme character varying(255),
    email_theme character varying(255),
    enabled boolean DEFAULT false NOT NULL,
    events_enabled boolean DEFAULT false NOT NULL,
    events_expiration bigint,
    login_theme character varying(255),
    name character varying(255),
    not_before integer,
    password_policy character varying(2550),
    registration_allowed boolean DEFAULT false NOT NULL,
    remember_me boolean DEFAULT false NOT NULL,
    reset_password_allowed boolean DEFAULT false NOT NULL,
    social boolean DEFAULT false NOT NULL,
    ssl_required character varying(255),
    sso_idle_timeout integer,
    sso_max_lifespan integer,
    update_profile_on_soc_login boolean DEFAULT false NOT NULL,
    verify_email boolean DEFAULT false NOT NULL,
    master_admin_client character varying(36),
    login_lifespan integer,
    internationalization_enabled boolean DEFAULT false NOT NULL,
    default_locale character varying(255),
    reg_email_as_username boolean DEFAULT false NOT NULL,
    admin_events_enabled boolean DEFAULT false NOT NULL,
    admin_events_details_enabled boolean DEFAULT false NOT NULL,
    edit_username_allowed boolean DEFAULT false NOT NULL,
    otp_policy_counter integer DEFAULT 0,
    otp_policy_window integer DEFAULT 1,
    otp_policy_period integer DEFAULT 30,
    otp_policy_digits integer DEFAULT 6,
    otp_policy_alg character varying(36) DEFAULT 'HmacSHA1'::character varying,
    otp_policy_type character varying(36) DEFAULT 'totp'::character varying,
    browser_flow character varying(36),
    registration_flow character varying(36),
    direct_grant_flow character varying(36),
    reset_credentials_flow character varying(36),
    client_auth_flow character varying(36),
    offline_session_idle_timeout integer DEFAULT 0,
    revoke_refresh_token boolean DEFAULT false NOT NULL,
    access_token_life_implicit integer DEFAULT 0,
    login_with_email_allowed boolean DEFAULT true NOT NULL,
    duplicate_emails_allowed boolean DEFAULT false NOT NULL,
    docker_auth_flow character varying(36),
    refresh_token_max_reuse integer DEFAULT 0,
    allow_user_managed_access boolean DEFAULT false NOT NULL,
    sso_max_lifespan_remember_me integer DEFAULT 0 NOT NULL,
    sso_idle_timeout_remember_me integer DEFAULT 0 NOT NULL,
    default_role character varying(255)
);


ALTER TABLE public.realm OWNER TO iwallet;

--
-- TOC entry 268 (class 1259 OID 17374)
-- Name: realm_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_attribute (
    name character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL,
    value text
);


ALTER TABLE public.realm_attribute OWNER TO iwallet;

--
-- TOC entry 269 (class 1259 OID 17379)
-- Name: realm_default_groups; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_default_groups (
    realm_id character varying(36) NOT NULL,
    group_id character varying(36) NOT NULL
);


ALTER TABLE public.realm_default_groups OWNER TO iwallet;

--
-- TOC entry 270 (class 1259 OID 17382)
-- Name: realm_enabled_event_types; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_enabled_event_types (
    realm_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.realm_enabled_event_types OWNER TO iwallet;

--
-- TOC entry 271 (class 1259 OID 17385)
-- Name: realm_events_listeners; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_events_listeners (
    realm_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.realm_events_listeners OWNER TO iwallet;

--
-- TOC entry 272 (class 1259 OID 17388)
-- Name: realm_localizations; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_localizations (
    realm_id character varying(255) NOT NULL,
    locale character varying(255) NOT NULL,
    texts text NOT NULL
);


ALTER TABLE public.realm_localizations OWNER TO iwallet;

--
-- TOC entry 273 (class 1259 OID 17393)
-- Name: realm_required_credential; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_required_credential (
    type character varying(255) NOT NULL,
    form_label character varying(255),
    input boolean DEFAULT false NOT NULL,
    secret boolean DEFAULT false NOT NULL,
    realm_id character varying(36) NOT NULL
);


ALTER TABLE public.realm_required_credential OWNER TO iwallet;

--
-- TOC entry 274 (class 1259 OID 17400)
-- Name: realm_smtp_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_smtp_config (
    realm_id character varying(36) NOT NULL,
    value character varying(255),
    name character varying(255) NOT NULL
);


ALTER TABLE public.realm_smtp_config OWNER TO iwallet;

--
-- TOC entry 275 (class 1259 OID 17405)
-- Name: realm_supported_locales; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.realm_supported_locales (
    realm_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.realm_supported_locales OWNER TO iwallet;

--
-- TOC entry 276 (class 1259 OID 17408)
-- Name: redirect_uris; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.redirect_uris (
    client_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.redirect_uris OWNER TO iwallet;

--
-- TOC entry 277 (class 1259 OID 17411)
-- Name: required_action_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.required_action_config (
    required_action_id character varying(36) NOT NULL,
    value text,
    name character varying(255) NOT NULL
);


ALTER TABLE public.required_action_config OWNER TO iwallet;

--
-- TOC entry 278 (class 1259 OID 17416)
-- Name: required_action_provider; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.required_action_provider (
    id character varying(36) NOT NULL,
    alias character varying(255),
    name character varying(255),
    realm_id character varying(36),
    enabled boolean DEFAULT false NOT NULL,
    default_action boolean DEFAULT false NOT NULL,
    provider_id character varying(255),
    priority integer
);


ALTER TABLE public.required_action_provider OWNER TO iwallet;

--
-- TOC entry 279 (class 1259 OID 17423)
-- Name: resource_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_attribute (
    id character varying(36) DEFAULT 'sybase-needs-something-here'::character varying NOT NULL,
    name character varying(255) NOT NULL,
    value character varying(255),
    resource_id character varying(36) NOT NULL
);


ALTER TABLE public.resource_attribute OWNER TO iwallet;

--
-- TOC entry 280 (class 1259 OID 17429)
-- Name: resource_policy; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_policy (
    resource_id character varying(36) NOT NULL,
    policy_id character varying(36) NOT NULL
);


ALTER TABLE public.resource_policy OWNER TO iwallet;

--
-- TOC entry 281 (class 1259 OID 17432)
-- Name: resource_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_scope (
    resource_id character varying(36) NOT NULL,
    scope_id character varying(36) NOT NULL
);


ALTER TABLE public.resource_scope OWNER TO iwallet;

--
-- TOC entry 282 (class 1259 OID 17435)
-- Name: resource_server; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_server (
    id character varying(36) NOT NULL,
    allow_rs_remote_mgmt boolean DEFAULT false NOT NULL,
    policy_enforce_mode smallint NOT NULL,
    decision_strategy smallint DEFAULT 1 NOT NULL
);


ALTER TABLE public.resource_server OWNER TO iwallet;

--
-- TOC entry 283 (class 1259 OID 17440)
-- Name: resource_server_perm_ticket; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_server_perm_ticket (
    id character varying(36) NOT NULL,
    owner character varying(255) NOT NULL,
    requester character varying(255) NOT NULL,
    created_timestamp bigint NOT NULL,
    granted_timestamp bigint,
    resource_id character varying(36) NOT NULL,
    scope_id character varying(36),
    resource_server_id character varying(36) NOT NULL,
    policy_id character varying(36)
);


ALTER TABLE public.resource_server_perm_ticket OWNER TO iwallet;

--
-- TOC entry 284 (class 1259 OID 17445)
-- Name: resource_server_policy; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_server_policy (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    description character varying(255),
    type character varying(255) NOT NULL,
    decision_strategy smallint,
    logic smallint,
    resource_server_id character varying(36) NOT NULL,
    owner character varying(255)
);


ALTER TABLE public.resource_server_policy OWNER TO iwallet;

--
-- TOC entry 285 (class 1259 OID 17450)
-- Name: resource_server_resource; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_server_resource (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    type character varying(255),
    icon_uri character varying(255),
    owner character varying(255) NOT NULL,
    resource_server_id character varying(36) NOT NULL,
    owner_managed_access boolean DEFAULT false NOT NULL,
    display_name character varying(255)
);


ALTER TABLE public.resource_server_resource OWNER TO iwallet;

--
-- TOC entry 286 (class 1259 OID 17456)
-- Name: resource_server_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_server_scope (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    icon_uri character varying(255),
    resource_server_id character varying(36) NOT NULL,
    display_name character varying(255)
);


ALTER TABLE public.resource_server_scope OWNER TO iwallet;

--
-- TOC entry 287 (class 1259 OID 17461)
-- Name: resource_uris; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.resource_uris (
    resource_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.resource_uris OWNER TO iwallet;

--
-- TOC entry 288 (class 1259 OID 17464)
-- Name: role_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.role_attribute (
    id character varying(36) NOT NULL,
    role_id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    value character varying(255)
);


ALTER TABLE public.role_attribute OWNER TO iwallet;

--
-- TOC entry 289 (class 1259 OID 17469)
-- Name: scope_mapping; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.scope_mapping (
    client_id character varying(36) NOT NULL,
    role_id character varying(36) NOT NULL
);


ALTER TABLE public.scope_mapping OWNER TO iwallet;

--
-- TOC entry 290 (class 1259 OID 17472)
-- Name: scope_policy; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.scope_policy (
    scope_id character varying(36) NOT NULL,
    policy_id character varying(36) NOT NULL
);


ALTER TABLE public.scope_policy OWNER TO iwallet;

--
-- TOC entry 291 (class 1259 OID 17475)
-- Name: user_attribute; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_attribute (
    name character varying(255) NOT NULL,
    value character varying(255),
    user_id character varying(36) NOT NULL,
    id character varying(36) DEFAULT 'sybase-needs-something-here'::character varying NOT NULL
);


ALTER TABLE public.user_attribute OWNER TO iwallet;

--
-- TOC entry 292 (class 1259 OID 17481)
-- Name: user_consent; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_consent (
    id character varying(36) NOT NULL,
    client_id character varying(255),
    user_id character varying(36) NOT NULL,
    created_date bigint,
    last_updated_date bigint,
    client_storage_provider character varying(36),
    external_client_id character varying(255)
);


ALTER TABLE public.user_consent OWNER TO iwallet;

--
-- TOC entry 293 (class 1259 OID 17486)
-- Name: user_consent_client_scope; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_consent_client_scope (
    user_consent_id character varying(36) NOT NULL,
    scope_id character varying(36) NOT NULL
);


ALTER TABLE public.user_consent_client_scope OWNER TO iwallet;

--
-- TOC entry 294 (class 1259 OID 17489)
-- Name: user_entity; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_entity (
    id character varying(36) NOT NULL,
    email character varying(255),
    email_constraint character varying(255),
    email_verified boolean DEFAULT false NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    federation_link character varying(255),
    first_name character varying(255),
    last_name character varying(255),
    realm_id character varying(255),
    username character varying(255),
    created_timestamp bigint,
    service_account_client_link character varying(255),
    not_before integer DEFAULT 0 NOT NULL
);


ALTER TABLE public.user_entity OWNER TO iwallet;

--
-- TOC entry 295 (class 1259 OID 17497)
-- Name: user_federation_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_federation_config (
    user_federation_provider_id character varying(36) NOT NULL,
    value character varying(255),
    name character varying(255) NOT NULL
);


ALTER TABLE public.user_federation_config OWNER TO iwallet;

--
-- TOC entry 296 (class 1259 OID 17502)
-- Name: user_federation_mapper; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_federation_mapper (
    id character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    federation_provider_id character varying(36) NOT NULL,
    federation_mapper_type character varying(255) NOT NULL,
    realm_id character varying(36) NOT NULL
);


ALTER TABLE public.user_federation_mapper OWNER TO iwallet;

--
-- TOC entry 297 (class 1259 OID 17507)
-- Name: user_federation_mapper_config; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_federation_mapper_config (
    user_federation_mapper_id character varying(36) NOT NULL,
    value character varying(255),
    name character varying(255) NOT NULL
);


ALTER TABLE public.user_federation_mapper_config OWNER TO iwallet;

--
-- TOC entry 298 (class 1259 OID 17512)
-- Name: user_federation_provider; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_federation_provider (
    id character varying(36) NOT NULL,
    changed_sync_period integer,
    display_name character varying(255),
    full_sync_period integer,
    last_sync integer,
    priority integer,
    provider_name character varying(255),
    realm_id character varying(36)
);


ALTER TABLE public.user_federation_provider OWNER TO iwallet;

--
-- TOC entry 299 (class 1259 OID 17517)
-- Name: user_group_membership; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_group_membership (
    group_id character varying(36) NOT NULL,
    user_id character varying(36) NOT NULL
);


ALTER TABLE public.user_group_membership OWNER TO iwallet;

--
-- TOC entry 300 (class 1259 OID 17520)
-- Name: user_required_action; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_required_action (
    user_id character varying(36) NOT NULL,
    required_action character varying(255) DEFAULT ' '::character varying NOT NULL
);


ALTER TABLE public.user_required_action OWNER TO iwallet;

--
-- TOC entry 301 (class 1259 OID 17524)
-- Name: user_role_mapping; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_role_mapping (
    role_id character varying(255) NOT NULL,
    user_id character varying(36) NOT NULL
);


ALTER TABLE public.user_role_mapping OWNER TO iwallet;

--
-- TOC entry 302 (class 1259 OID 17527)
-- Name: user_session; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_session (
    id character varying(36) NOT NULL,
    auth_method character varying(255),
    ip_address character varying(255),
    last_session_refresh integer,
    login_username character varying(255),
    realm_id character varying(255),
    remember_me boolean DEFAULT false NOT NULL,
    started integer,
    user_id character varying(255),
    user_session_state integer,
    broker_session_id character varying(255),
    broker_user_id character varying(255)
);


ALTER TABLE public.user_session OWNER TO iwallet;

--
-- TOC entry 303 (class 1259 OID 17533)
-- Name: user_session_note; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.user_session_note (
    user_session character varying(36) NOT NULL,
    name character varying(255) NOT NULL,
    value character varying(2048)
);


ALTER TABLE public.user_session_note OWNER TO iwallet;

--
-- TOC entry 304 (class 1259 OID 17538)
-- Name: username_login_failure; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.username_login_failure (
    realm_id character varying(36) NOT NULL,
    username character varying(255) NOT NULL,
    failed_login_not_before integer,
    last_failure bigint,
    last_ip_failure character varying(255),
    num_failures integer
);


ALTER TABLE public.username_login_failure OWNER TO iwallet;

--
-- TOC entry 305 (class 1259 OID 17543)
-- Name: web_origins; Type: TABLE; Schema: public; Owner: iwallet
--

CREATE TABLE public.web_origins (
    client_id character varying(36) NOT NULL,
    value character varying(255) NOT NULL
);


ALTER TABLE public.web_origins OWNER TO iwallet;

--
-- TOC entry 4145 (class 0 OID 17082)
-- Dependencies: 214
-- Data for Name: admin_event_entity; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.admin_event_entity (id, admin_event_time, realm_id, operation_type, auth_realm_id, auth_client_id, auth_user_id, ip_address, resource_path, representation, error, resource_type) FROM stdin;
\.


--
-- TOC entry 4146 (class 0 OID 17087)
-- Dependencies: 215
-- Data for Name: associated_policy; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.associated_policy (policy_id, associated_policy_id) FROM stdin;
\.


--
-- TOC entry 4147 (class 0 OID 17090)
-- Dependencies: 216
-- Data for Name: authentication_execution; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.authentication_execution (id, alias, authenticator, realm_id, flow_id, requirement, priority, authenticator_flow, auth_flow_id, auth_config) FROM stdin;
a97e2e59-5cef-4c81-ae42-6f07b43aaa01	\N	auth-cookie	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	2	10	f	\N	\N
22476a1e-7dcd-41e1-84e8-5b9678ae019d	\N	auth-spnego	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	3	20	f	\N	\N
5627a43c-5bd7-4a86-a08c-aac02dbc4ba7	\N	identity-provider-redirector	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	2	25	f	\N	\N
ca8dfb59-4d1c-4038-a161-9c717288ca41	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	2	30	t	21cd21c3-d5d9-4179-99dd-ccd253dd3321	\N
5889c0fb-3bee-41f5-8427-9a0edde77182	\N	auth-username-password-form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	21cd21c3-d5d9-4179-99dd-ccd253dd3321	0	10	f	\N	\N
8a92bb92-c4ae-432a-ae14-d52d48c770ce	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	21cd21c3-d5d9-4179-99dd-ccd253dd3321	1	20	t	06d51a12-a6a6-43e8-a6b3-6a19c5514394	\N
a89356e1-4dbe-4d6e-96cc-e6bcbe1f7756	\N	conditional-user-configured	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	06d51a12-a6a6-43e8-a6b3-6a19c5514394	0	10	f	\N	\N
c2559382-4b58-410a-a71d-489ae1587764	\N	auth-otp-form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	06d51a12-a6a6-43e8-a6b3-6a19c5514394	0	20	f	\N	\N
7590ebca-f174-457f-93bd-d867c99009d8	\N	direct-grant-validate-username	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	df783192-1bf0-4053-ba02-fbf607c91cf2	0	10	f	\N	\N
fc346928-be51-4452-b142-1f434dc5f611	\N	direct-grant-validate-password	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	df783192-1bf0-4053-ba02-fbf607c91cf2	0	20	f	\N	\N
89c042f9-1fd5-46ae-bfe3-ebb475119802	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	df783192-1bf0-4053-ba02-fbf607c91cf2	1	30	t	eb865f8e-1427-4736-8ed6-5d941d23dec7	\N
582b5373-b41b-49b1-8fba-16e3b6a79b4b	\N	conditional-user-configured	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	eb865f8e-1427-4736-8ed6-5d941d23dec7	0	10	f	\N	\N
59a08417-24cb-4b82-af4f-50f13556d7ea	\N	direct-grant-validate-otp	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	eb865f8e-1427-4736-8ed6-5d941d23dec7	0	20	f	\N	\N
87952296-90ca-48fc-9926-5a0b20826b1b	\N	registration-page-form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d6b77025-4e99-400c-88cc-9ac1ace26032	0	10	t	b439efa7-e5a3-4efe-8df8-66590f1bec58	\N
e10e75b3-6c5b-4c3b-aa70-a1849273232c	\N	registration-user-creation	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	b439efa7-e5a3-4efe-8df8-66590f1bec58	0	20	f	\N	\N
b4788b25-6583-4a46-856c-b345a4ff6b6a	\N	registration-profile-action	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	b439efa7-e5a3-4efe-8df8-66590f1bec58	0	40	f	\N	\N
9cae746e-f53b-4b08-b745-e4c4fc2392f2	\N	registration-password-action	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	b439efa7-e5a3-4efe-8df8-66590f1bec58	0	50	f	\N	\N
4b8ed44a-5c8a-44d8-9bd8-1801150cfd99	\N	registration-recaptcha-action	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	b439efa7-e5a3-4efe-8df8-66590f1bec58	3	60	f	\N	\N
ecb89419-a4e6-4f9f-be8b-910303e1ac24	\N	reset-credentials-choose-user	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	0	10	f	\N	\N
f62795bc-e806-4510-8090-4cb5386e8bef	\N	reset-credential-email	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	0	20	f	\N	\N
88478460-0027-4df3-a51d-1d3697c70386	\N	reset-password	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	0	30	f	\N	\N
7ed8f79f-bf5f-442a-a3b0-b9719e921909	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	1	40	t	c49af14f-798e-4702-a255-eaefb409aee6	\N
bbe2d3cf-cf77-450e-ba1c-1c1758a13240	\N	conditional-user-configured	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	c49af14f-798e-4702-a255-eaefb409aee6	0	10	f	\N	\N
fa47260c-ed9a-4e1e-a856-c732bac54bfc	\N	reset-otp	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	c49af14f-798e-4702-a255-eaefb409aee6	0	20	f	\N	\N
5675bba2-fc59-4943-88eb-8a83cfb791d8	\N	client-secret	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	e6a75012-3219-47f5-b340-1a1119628fd7	2	10	f	\N	\N
04a3e6a5-0fe1-43cc-ba24-f8ea1b8d20d5	\N	client-jwt	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	e6a75012-3219-47f5-b340-1a1119628fd7	2	20	f	\N	\N
1012239d-f92d-4794-9f3e-3e3e8aa774d4	\N	client-secret-jwt	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	e6a75012-3219-47f5-b340-1a1119628fd7	2	30	f	\N	\N
bf8ffe73-f2a4-408a-be63-6500413c530d	\N	client-x509	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	e6a75012-3219-47f5-b340-1a1119628fd7	2	40	f	\N	\N
fcd7b3e5-0513-40a7-9362-372b3277e420	\N	idp-review-profile	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	17dedc8c-ef9d-47b4-b2cf-95c9bd309a8f	0	10	f	\N	051c2c4b-0b7b-49b5-94a3-f0a40fb5d0a4
169e8feb-f29c-41fd-92dc-6b42a8162cea	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	17dedc8c-ef9d-47b4-b2cf-95c9bd309a8f	0	20	t	1e1c2153-e994-4e19-8829-74bc35ccbf74	\N
3181d697-2f5f-4c27-96df-755d1e9b2564	\N	idp-create-user-if-unique	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1e1c2153-e994-4e19-8829-74bc35ccbf74	2	10	f	\N	73a6ea68-415d-4a9f-9f30-072f075aa99e
71935f78-e513-41cb-9b08-8451dd59f9bd	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1e1c2153-e994-4e19-8829-74bc35ccbf74	2	20	t	000dffa6-92e7-441f-8a09-1f3dd071e059	\N
85ff7a78-b862-44e6-a443-dd3eb25d58a1	\N	idp-confirm-link	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	000dffa6-92e7-441f-8a09-1f3dd071e059	0	10	f	\N	\N
c4099d79-273c-42cf-8b01-fd6c71b3eafe	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	000dffa6-92e7-441f-8a09-1f3dd071e059	0	20	t	4d76eb1d-ab66-46e3-8488-37c7dc156235	\N
c48426c0-f7ec-4aed-91b1-f186e3b480aa	\N	idp-email-verification	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	4d76eb1d-ab66-46e3-8488-37c7dc156235	2	10	f	\N	\N
062b5c9a-440e-480e-9d18-67a53aea35ce	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	4d76eb1d-ab66-46e3-8488-37c7dc156235	2	20	t	4f64ff8b-8127-41bb-acee-f6867328609a	\N
e77f4d11-4a20-49f4-819e-50985bba2770	\N	idp-username-password-form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	4f64ff8b-8127-41bb-acee-f6867328609a	0	10	f	\N	\N
a574e580-2a7e-4a96-8fce-a1b72c9d5052	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	4f64ff8b-8127-41bb-acee-f6867328609a	1	20	t	1501af70-80ae-4b24-bcdc-01342866dde7	\N
8d027d1e-686d-43d2-b898-9b8ee3a0e752	\N	conditional-user-configured	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1501af70-80ae-4b24-bcdc-01342866dde7	0	10	f	\N	\N
9ec1e05b-55d5-4477-8998-410767a4f254	\N	auth-otp-form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1501af70-80ae-4b24-bcdc-01342866dde7	0	20	f	\N	\N
fd5ad8f0-3ca9-4838-9328-8f6bdb58704a	\N	http-basic-authenticator	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	211ff78f-0693-4dd8-8051-c4d906cb7253	0	10	f	\N	\N
cf35609c-e858-45e3-b3c0-5be784ec6fcb	\N	docker-http-basic-authenticator	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	00fbe4c5-dcf3-4bbc-85ac-03eb300b1246	0	10	f	\N	\N
9e11c877-1ebd-418e-8ae1-559a432dcaa0	\N	no-cookie-redirect	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	6250a05a-21ea-4063-8c0b-62ecab1e602f	0	10	f	\N	\N
a2edff37-a27f-4cd0-9cad-82c3236d7148	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	6250a05a-21ea-4063-8c0b-62ecab1e602f	0	20	t	435e76fa-5517-4ffe-82a0-104a65152734	\N
64c075e1-49fe-4b26-84cd-1fe088e5abce	\N	basic-auth	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	435e76fa-5517-4ffe-82a0-104a65152734	0	10	f	\N	\N
98c9390a-97b9-4986-be67-fa26e47aa8e8	\N	basic-auth-otp	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	435e76fa-5517-4ffe-82a0-104a65152734	3	20	f	\N	\N
c71ea1b2-e1ec-4029-9f0e-838ab478eb00	\N	auth-spnego	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	435e76fa-5517-4ffe-82a0-104a65152734	3	30	f	\N	\N
f05573c4-0f3a-43e2-8134-c9db91e80a11	\N	auth-cookie	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1c68fc69-574b-4e89-b04b-d9fb9277696b	2	10	f	\N	\N
6052e190-5b44-425c-a8f9-0844c21e6506	\N	auth-spnego	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1c68fc69-574b-4e89-b04b-d9fb9277696b	3	20	f	\N	\N
6a4abda5-edc0-4fe0-a43c-4249519be69b	\N	identity-provider-redirector	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1c68fc69-574b-4e89-b04b-d9fb9277696b	2	25	f	\N	\N
e0c381be-4797-45b0-97c6-508c509fa766	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1c68fc69-574b-4e89-b04b-d9fb9277696b	2	30	t	b8d713bf-a12b-4d08-9774-5204e6879d9b	\N
6d4ab4f7-80c0-4543-8268-e2b630c21554	\N	auth-username-password-form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b8d713bf-a12b-4d08-9774-5204e6879d9b	0	10	f	\N	\N
59af413f-fad3-435e-8038-428be007a19f	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b8d713bf-a12b-4d08-9774-5204e6879d9b	1	20	t	21e42fb0-c5d6-4147-9656-2138008d28ec	\N
02767d61-6fef-4032-ab4b-6d7507175800	\N	conditional-user-configured	91b6368f-f02a-4e5b-8d27-20da1c2372ce	21e42fb0-c5d6-4147-9656-2138008d28ec	0	10	f	\N	\N
4108bf5f-af83-480e-bf6f-a870b53ac3fb	\N	auth-otp-form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	21e42fb0-c5d6-4147-9656-2138008d28ec	0	20	f	\N	\N
1328ad1f-6ada-4ec4-9c04-6468e7155544	\N	direct-grant-validate-username	91b6368f-f02a-4e5b-8d27-20da1c2372ce	8b9f414a-a1cc-4c77-a79b-b57412276ef7	0	10	f	\N	\N
f14d2a67-f228-4bc9-b6c6-2ae9760e9aba	\N	direct-grant-validate-password	91b6368f-f02a-4e5b-8d27-20da1c2372ce	8b9f414a-a1cc-4c77-a79b-b57412276ef7	0	20	f	\N	\N
edc9d07f-d039-4607-97e3-07bc9096933a	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	8b9f414a-a1cc-4c77-a79b-b57412276ef7	1	30	t	961899b4-7bbb-49ac-b015-2fe8ce581333	\N
d02b1fe1-4c5b-433a-a1d8-4e5b2e38f323	\N	conditional-user-configured	91b6368f-f02a-4e5b-8d27-20da1c2372ce	961899b4-7bbb-49ac-b015-2fe8ce581333	0	10	f	\N	\N
f08b9ab8-2a43-4360-9451-9f8f16560df9	\N	direct-grant-validate-otp	91b6368f-f02a-4e5b-8d27-20da1c2372ce	961899b4-7bbb-49ac-b015-2fe8ce581333	0	20	f	\N	\N
2fc57622-0c35-4c36-b1c3-7a3e0bc6504c	\N	registration-page-form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	47922ad7-02a6-4f44-ab46-ddd537b9fa95	0	10	t	b1d55014-b29e-473d-8634-54de18593db7	\N
18df27ac-fc5b-4cc3-9215-e4bfb3984c19	\N	registration-user-creation	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b1d55014-b29e-473d-8634-54de18593db7	0	20	f	\N	\N
e01db93b-38ad-4e54-acf6-3450b06bb732	\N	registration-profile-action	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b1d55014-b29e-473d-8634-54de18593db7	0	40	f	\N	\N
d0762351-6fba-490f-88f5-cdd18ce03d0b	\N	registration-password-action	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b1d55014-b29e-473d-8634-54de18593db7	0	50	f	\N	\N
9dd49071-a239-4d9a-ba90-eff9ac522efb	\N	registration-recaptcha-action	91b6368f-f02a-4e5b-8d27-20da1c2372ce	b1d55014-b29e-473d-8634-54de18593db7	3	60	f	\N	\N
c032a32b-8d6d-40b5-941d-267732223bb6	\N	reset-credentials-choose-user	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0142b7d1-5a1a-4327-84fe-f44313bef021	0	10	f	\N	\N
f06f4ad1-851f-4ced-9fc1-d0fc822df181	\N	reset-credential-email	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0142b7d1-5a1a-4327-84fe-f44313bef021	0	20	f	\N	\N
84669b8e-5869-43f4-a715-1b6bbae6a667	\N	reset-password	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0142b7d1-5a1a-4327-84fe-f44313bef021	0	30	f	\N	\N
636c8231-1ef9-43ca-a325-dcb269e81ad7	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0142b7d1-5a1a-4327-84fe-f44313bef021	1	40	t	556731b0-e0f7-4a41-bf8c-855f7288c19d	\N
cf2ad8bf-a68e-4fbc-a213-a492eb6d3d77	\N	conditional-user-configured	91b6368f-f02a-4e5b-8d27-20da1c2372ce	556731b0-e0f7-4a41-bf8c-855f7288c19d	0	10	f	\N	\N
5ab34892-f127-4007-afbd-86e57639b55f	\N	reset-otp	91b6368f-f02a-4e5b-8d27-20da1c2372ce	556731b0-e0f7-4a41-bf8c-855f7288c19d	0	20	f	\N	\N
dcb0906e-fc32-41b3-9d59-456ca88d6de3	\N	client-secret	91b6368f-f02a-4e5b-8d27-20da1c2372ce	22a40943-29eb-4936-baf5-cd00dbcce733	2	10	f	\N	\N
043c1c17-850a-4daf-a6f5-ceb3045be0a0	\N	client-jwt	91b6368f-f02a-4e5b-8d27-20da1c2372ce	22a40943-29eb-4936-baf5-cd00dbcce733	2	20	f	\N	\N
423f4aee-fa7a-4a48-ae93-b3fb525f8b40	\N	client-secret-jwt	91b6368f-f02a-4e5b-8d27-20da1c2372ce	22a40943-29eb-4936-baf5-cd00dbcce733	2	30	f	\N	\N
ceb922b2-9b10-49a9-a79b-3d93b2b032f6	\N	client-x509	91b6368f-f02a-4e5b-8d27-20da1c2372ce	22a40943-29eb-4936-baf5-cd00dbcce733	2	40	f	\N	\N
33693466-4ef3-48aa-b66b-6855615980e7	\N	idp-review-profile	91b6368f-f02a-4e5b-8d27-20da1c2372ce	cfe132f6-453d-4663-bebf-9a6625a62c66	0	10	f	\N	fec5b0a2-e789-4751-b888-a4b208171410
9480b3ab-58aa-466b-a8d2-8c034903e1e2	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	cfe132f6-453d-4663-bebf-9a6625a62c66	0	20	t	3aee2dfa-e980-4f60-8e85-57c38b94f488	\N
85bf4d18-cfe2-4ca3-87e5-d8ac584a961b	\N	idp-create-user-if-unique	91b6368f-f02a-4e5b-8d27-20da1c2372ce	3aee2dfa-e980-4f60-8e85-57c38b94f488	2	10	f	\N	a53a4e42-27c5-464e-ab03-e09fa3bbed53
2f988490-d7ce-4faf-bf5f-68df327f6d13	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	3aee2dfa-e980-4f60-8e85-57c38b94f488	2	20	t	350c76da-a780-4de9-ae1c-27d974ecbeae	\N
30b32327-1fd7-4a57-aa09-e9d152fee082	\N	idp-confirm-link	91b6368f-f02a-4e5b-8d27-20da1c2372ce	350c76da-a780-4de9-ae1c-27d974ecbeae	0	10	f	\N	\N
f683cfad-d51d-4721-9eb0-bcca556fd820	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	350c76da-a780-4de9-ae1c-27d974ecbeae	0	20	t	09b9e350-74da-4973-8f1d-fd316859d0c3	\N
acd45858-b39b-44e1-9902-6bab2a549270	\N	idp-email-verification	91b6368f-f02a-4e5b-8d27-20da1c2372ce	09b9e350-74da-4973-8f1d-fd316859d0c3	2	10	f	\N	\N
f1e18c28-5251-433d-a4f7-d6c28e76f6bd	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	09b9e350-74da-4973-8f1d-fd316859d0c3	2	20	t	ae3e38e1-a234-4735-b821-1a2aa8313d87	\N
7bb5c33a-e36c-40c7-b721-4abb44d18ba4	\N	idp-username-password-form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	ae3e38e1-a234-4735-b821-1a2aa8313d87	0	10	f	\N	\N
8b58efe1-f0c7-4f5d-9422-d0f7591466ec	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	ae3e38e1-a234-4735-b821-1a2aa8313d87	1	20	t	d072246f-0cf8-40fc-9d02-fb0aceaaec12	\N
4eef35fb-bf05-4234-8a91-a958f1f95a6c	\N	conditional-user-configured	91b6368f-f02a-4e5b-8d27-20da1c2372ce	d072246f-0cf8-40fc-9d02-fb0aceaaec12	0	10	f	\N	\N
1d771168-d664-40b4-b6ed-45dc75fc25ab	\N	auth-otp-form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	d072246f-0cf8-40fc-9d02-fb0aceaaec12	0	20	f	\N	\N
4929f622-bc00-4faf-9aff-9dabedbc1e38	\N	http-basic-authenticator	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f3a68fe1-2bc2-4985-a777-2419945ec6a1	0	10	f	\N	\N
9433405b-26ff-48d1-af98-e7f2e77e606f	\N	docker-http-basic-authenticator	91b6368f-f02a-4e5b-8d27-20da1c2372ce	fe522331-6900-4f8f-abbb-866902f71fd3	0	10	f	\N	\N
6fcfd813-b82d-4907-99c6-321caacf4599	\N	no-cookie-redirect	91b6368f-f02a-4e5b-8d27-20da1c2372ce	dfe0260f-566b-4885-a01a-9b720e311993	0	10	f	\N	\N
ec759756-519f-4c46-806a-624d6c099b62	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	dfe0260f-566b-4885-a01a-9b720e311993	0	20	t	4f82a568-88b0-4835-be1f-a26544d2ef52	\N
3d93865d-0fa8-43fc-90a4-a93c74ced908	\N	basic-auth	91b6368f-f02a-4e5b-8d27-20da1c2372ce	4f82a568-88b0-4835-be1f-a26544d2ef52	0	10	f	\N	\N
1277e961-9aef-4fe2-8443-8cd20df5866e	\N	basic-auth-otp	91b6368f-f02a-4e5b-8d27-20da1c2372ce	4f82a568-88b0-4835-be1f-a26544d2ef52	3	20	f	\N	\N
ad365307-49e9-4411-bde2-d7124382e694	\N	auth-spnego	91b6368f-f02a-4e5b-8d27-20da1c2372ce	4f82a568-88b0-4835-be1f-a26544d2ef52	3	30	f	\N	\N
\.


--
-- TOC entry 4148 (class 0 OID 17094)
-- Dependencies: 217
-- Data for Name: authentication_flow; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.authentication_flow (id, alias, description, realm_id, provider_id, top_level, built_in) FROM stdin;
88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	browser	browser based authentication	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
21cd21c3-d5d9-4179-99dd-ccd253dd3321	forms	Username, password, otp and other auth forms.	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
06d51a12-a6a6-43e8-a6b3-6a19c5514394	Browser - Conditional OTP	Flow to determine if the OTP is required for the authentication	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
df783192-1bf0-4053-ba02-fbf607c91cf2	direct grant	OpenID Connect Resource Owner Grant	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
eb865f8e-1427-4736-8ed6-5d941d23dec7	Direct Grant - Conditional OTP	Flow to determine if the OTP is required for the authentication	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
d6b77025-4e99-400c-88cc-9ac1ace26032	registration	registration flow	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
b439efa7-e5a3-4efe-8df8-66590f1bec58	registration form	registration form	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	form-flow	f	t
d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	reset credentials	Reset credentials for a user if they forgot their password or something	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
c49af14f-798e-4702-a255-eaefb409aee6	Reset - Conditional OTP	Flow to determine if the OTP should be reset or not. Set to REQUIRED to force.	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
e6a75012-3219-47f5-b340-1a1119628fd7	clients	Base authentication for clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	client-flow	t	t
17dedc8c-ef9d-47b4-b2cf-95c9bd309a8f	first broker login	Actions taken after first broker login with identity provider account, which is not yet linked to any Keycloak account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
1e1c2153-e994-4e19-8829-74bc35ccbf74	User creation or linking	Flow for the existing/non-existing user alternatives	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
000dffa6-92e7-441f-8a09-1f3dd071e059	Handle Existing Account	Handle what to do if there is existing account with same email/username like authenticated identity provider	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
4d76eb1d-ab66-46e3-8488-37c7dc156235	Account verification options	Method with which to verity the existing account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
4f64ff8b-8127-41bb-acee-f6867328609a	Verify Existing Account by Re-authentication	Reauthentication of existing account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
1501af70-80ae-4b24-bcdc-01342866dde7	First broker login - Conditional OTP	Flow to determine if the OTP is required for the authentication	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
211ff78f-0693-4dd8-8051-c4d906cb7253	saml ecp	SAML ECP Profile Authentication Flow	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
00fbe4c5-dcf3-4bbc-85ac-03eb300b1246	docker auth	Used by Docker clients to authenticate against the IDP	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
6250a05a-21ea-4063-8c0b-62ecab1e602f	http challenge	An authentication flow based on challenge-response HTTP Authentication Schemes	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	t	t
435e76fa-5517-4ffe-82a0-104a65152734	Authentication Options	Authentication options.	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	basic-flow	f	t
1c68fc69-574b-4e89-b04b-d9fb9277696b	browser	browser based authentication	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
b8d713bf-a12b-4d08-9774-5204e6879d9b	forms	Username, password, otp and other auth forms.	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
21e42fb0-c5d6-4147-9656-2138008d28ec	Browser - Conditional OTP	Flow to determine if the OTP is required for the authentication	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
8b9f414a-a1cc-4c77-a79b-b57412276ef7	direct grant	OpenID Connect Resource Owner Grant	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
961899b4-7bbb-49ac-b015-2fe8ce581333	Direct Grant - Conditional OTP	Flow to determine if the OTP is required for the authentication	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
47922ad7-02a6-4f44-ab46-ddd537b9fa95	registration	registration flow	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
b1d55014-b29e-473d-8634-54de18593db7	registration form	registration form	91b6368f-f02a-4e5b-8d27-20da1c2372ce	form-flow	f	t
0142b7d1-5a1a-4327-84fe-f44313bef021	reset credentials	Reset credentials for a user if they forgot their password or something	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
556731b0-e0f7-4a41-bf8c-855f7288c19d	Reset - Conditional OTP	Flow to determine if the OTP should be reset or not. Set to REQUIRED to force.	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
22a40943-29eb-4936-baf5-cd00dbcce733	clients	Base authentication for clients	91b6368f-f02a-4e5b-8d27-20da1c2372ce	client-flow	t	t
cfe132f6-453d-4663-bebf-9a6625a62c66	first broker login	Actions taken after first broker login with identity provider account, which is not yet linked to any Keycloak account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
3aee2dfa-e980-4f60-8e85-57c38b94f488	User creation or linking	Flow for the existing/non-existing user alternatives	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
350c76da-a780-4de9-ae1c-27d974ecbeae	Handle Existing Account	Handle what to do if there is existing account with same email/username like authenticated identity provider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
09b9e350-74da-4973-8f1d-fd316859d0c3	Account verification options	Method with which to verity the existing account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
ae3e38e1-a234-4735-b821-1a2aa8313d87	Verify Existing Account by Re-authentication	Reauthentication of existing account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
d072246f-0cf8-40fc-9d02-fb0aceaaec12	First broker login - Conditional OTP	Flow to determine if the OTP is required for the authentication	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
f3a68fe1-2bc2-4985-a777-2419945ec6a1	saml ecp	SAML ECP Profile Authentication Flow	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
fe522331-6900-4f8f-abbb-866902f71fd3	docker auth	Used by Docker clients to authenticate against the IDP	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
dfe0260f-566b-4885-a01a-9b720e311993	http challenge	An authentication flow based on challenge-response HTTP Authentication Schemes	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	t	t
4f82a568-88b0-4835-be1f-a26544d2ef52	Authentication Options	Authentication options.	91b6368f-f02a-4e5b-8d27-20da1c2372ce	basic-flow	f	t
\.


--
-- TOC entry 4149 (class 0 OID 17102)
-- Dependencies: 218
-- Data for Name: authenticator_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.authenticator_config (id, alias, realm_id) FROM stdin;
051c2c4b-0b7b-49b5-94a3-f0a40fb5d0a4	review profile config	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42
73a6ea68-415d-4a9f-9f30-072f075aa99e	create unique user config	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42
fec5b0a2-e789-4751-b888-a4b208171410	review profile config	91b6368f-f02a-4e5b-8d27-20da1c2372ce
a53a4e42-27c5-464e-ab03-e09fa3bbed53	create unique user config	91b6368f-f02a-4e5b-8d27-20da1c2372ce
\.


--
-- TOC entry 4150 (class 0 OID 17105)
-- Dependencies: 219
-- Data for Name: authenticator_config_entry; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.authenticator_config_entry (authenticator_id, value, name) FROM stdin;
051c2c4b-0b7b-49b5-94a3-f0a40fb5d0a4	missing	update.profile.on.first.login
73a6ea68-415d-4a9f-9f30-072f075aa99e	false	require.password.update.after.registration
a53a4e42-27c5-464e-ab03-e09fa3bbed53	false	require.password.update.after.registration
fec5b0a2-e789-4751-b888-a4b208171410	missing	update.profile.on.first.login
\.


--
-- TOC entry 4151 (class 0 OID 17110)
-- Dependencies: 220
-- Data for Name: broker_link; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.broker_link (identity_provider, storage_provider_id, realm_id, broker_user_id, broker_username, token, user_id) FROM stdin;
\.


--
-- TOC entry 4152 (class 0 OID 17115)
-- Dependencies: 221
-- Data for Name: client; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client (id, enabled, full_scope_allowed, client_id, not_before, public_client, secret, base_url, bearer_only, management_url, surrogate_auth_required, realm_id, protocol, node_rereg_timeout, frontchannel_logout, consent_required, name, service_accounts_enabled, client_authenticator_type, root_url, description, registration_token, standard_flow_enabled, implicit_flow_enabled, direct_access_grants_enabled, always_display_in_console) FROM stdin;
a3527544-6fee-43dc-ada4-6a837c417f79	t	f	master-realm	0	f	\N	\N	t	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	0	f	f	master Realm	f	client-secret	\N	\N	\N	t	f	f	f
fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	f	account	0	t	\N	/realms/master/account/	f	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	openid-connect	0	f	f	${client_account}	f	client-secret	${authBaseUrl}	\N	\N	t	f	f	f
2df1bef9-57cf-4b20-8103-f80c0fced836	t	f	account-console	0	t	\N	/realms/master/account/	f	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	openid-connect	0	f	f	${client_account-console}	f	client-secret	${authBaseUrl}	\N	\N	t	f	f	f
906251b3-a204-4f52-a3d2-91730c88c912	t	f	broker	0	f	\N	\N	t	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	openid-connect	0	f	f	${client_broker}	f	client-secret	\N	\N	\N	t	f	f	f
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	t	f	security-admin-console	0	t	\N	/admin/master/console/	f	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	openid-connect	0	f	f	${client_security-admin-console}	f	client-secret	${authAdminUrl}	\N	\N	t	f	f	f
91affa78-ed4c-4030-8b3f-6048c25d1117	t	f	admin-cli	0	t	\N	\N	f	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	openid-connect	0	f	f	${client_admin-cli}	f	client-secret	\N	\N	\N	f	f	t	f
ae5a42c5-047b-45ce-a7c8-08be461cb061	t	f	ewallet-realm	0	f	\N	\N	t	\N	f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	0	f	f	ewallet Realm	f	client-secret	\N	\N	\N	t	f	f	f
16b5819e-8457-41ad-814a-a7569640bb50	t	f	realm-management	0	f	\N	\N	t	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_realm-management}	f	client-secret	\N	\N	\N	t	f	f	f
5c160694-36da-4b50-b5d4-40a850a0742e	t	f	account	0	t	\N	/realms/ewallet/account/	f	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_account}	f	client-secret	${authBaseUrl}	\N	\N	t	f	f	f
4801f7db-6f2d-405c-9bf8-2690514d6546	t	f	account-console	0	t	\N	/realms/ewallet/account/	f	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_account-console}	f	client-secret	${authBaseUrl}	\N	\N	t	f	f	f
9966846b-a7aa-4faf-b259-3ef55d70fd39	t	f	broker	0	f	\N	\N	t	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_broker}	f	client-secret	\N	\N	\N	t	f	f	f
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	t	f	security-admin-console	0	t	\N	/admin/ewallet/console/	f	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_security-admin-console}	f	client-secret	${authAdminUrl}	\N	\N	t	f	f	f
06d0491e-62b5-4df2-b8a3-edc7c37d4941	t	f	admin-cli	0	t	\N	\N	f	\N	f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	0	f	f	${client_admin-cli}	f	client-secret	\N	\N	\N	f	f	t	f
3b4c345b-bc78-41d3-b010-de6e5eef0a67	t	t	ewallet-cli-client	0	f	kEBJZAOfIS08tGjpEX0NqiPch49B46WK		f		f	91b6368f-f02a-4e5b-8d27-20da1c2372ce	openid-connect	-1	t	f		t	client-secret			\N	t	f	t	f
\.


--
-- TOC entry 4153 (class 0 OID 17133)
-- Dependencies: 222
-- Data for Name: client_attributes; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_attributes (client_id, name, value) FROM stdin;
fbf96de2-0cba-41c0-a16e-a72847b30ec7	post.logout.redirect.uris	+
2df1bef9-57cf-4b20-8103-f80c0fced836	post.logout.redirect.uris	+
2df1bef9-57cf-4b20-8103-f80c0fced836	pkce.code.challenge.method	S256
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	post.logout.redirect.uris	+
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	pkce.code.challenge.method	S256
5c160694-36da-4b50-b5d4-40a850a0742e	post.logout.redirect.uris	+
4801f7db-6f2d-405c-9bf8-2690514d6546	post.logout.redirect.uris	+
4801f7db-6f2d-405c-9bf8-2690514d6546	pkce.code.challenge.method	S256
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	post.logout.redirect.uris	+
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	pkce.code.challenge.method	S256
3b4c345b-bc78-41d3-b010-de6e5eef0a67	client.secret.creation.time	1701069138
3b4c345b-bc78-41d3-b010-de6e5eef0a67	oauth2.device.authorization.grant.enabled	false
3b4c345b-bc78-41d3-b010-de6e5eef0a67	oidc.ciba.grant.enabled	false
3b4c345b-bc78-41d3-b010-de6e5eef0a67	backchannel.logout.session.required	true
3b4c345b-bc78-41d3-b010-de6e5eef0a67	backchannel.logout.revoke.offline.tokens	false
\.


--
-- TOC entry 4154 (class 0 OID 17138)
-- Dependencies: 223
-- Data for Name: client_auth_flow_bindings; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_auth_flow_bindings (client_id, flow_id, binding_name) FROM stdin;
\.


--
-- TOC entry 4155 (class 0 OID 17141)
-- Dependencies: 224
-- Data for Name: client_initial_access; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_initial_access (id, realm_id, "timestamp", expiration, count, remaining_count) FROM stdin;
\.


--
-- TOC entry 4156 (class 0 OID 17144)
-- Dependencies: 225
-- Data for Name: client_node_registrations; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_node_registrations (client_id, value, name) FROM stdin;
\.


--
-- TOC entry 4157 (class 0 OID 17147)
-- Dependencies: 226
-- Data for Name: client_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_scope (id, name, realm_id, description, protocol) FROM stdin;
ce4ad9cf-f539-4a87-95b3-f8acb3049f30	offline_access	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect built-in scope: offline_access	openid-connect
381f4fba-f8b9-438e-9b70-9bb069aa51d5	role_list	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	SAML role list	saml
3598bb04-1a67-452f-b34d-a5c36dd4eb53	profile	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect built-in scope: profile	openid-connect
7160e6ff-ed27-4ac7-846f-98ebd10151f4	email	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect built-in scope: email	openid-connect
c6422b16-9a88-49e7-858c-f9c1ceff2626	address	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect built-in scope: address	openid-connect
d546d0c6-e9c3-480a-b23a-ca089a8c56c4	phone	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect built-in scope: phone	openid-connect
4a13fdd6-8e1e-4143-b515-fa89eebba815	roles	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect scope for add user roles to the access token	openid-connect
76f71b6c-c13c-4fb2-a13a-26bf7ae62391	web-origins	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect scope for add allowed web origins to the access token	openid-connect
72ee10f6-18b1-4564-997e-429dafbf100e	microprofile-jwt	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	Microprofile - JWT built-in scope	openid-connect
d32ceed5-4174-4c10-80bc-201999be4f35	acr	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	OpenID Connect scope for add acr (authentication context class reference) to the token	openid-connect
c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	offline_access	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect built-in scope: offline_access	openid-connect
8aa2ed33-fe05-404b-b425-fe52206731db	role_list	91b6368f-f02a-4e5b-8d27-20da1c2372ce	SAML role list	saml
c691ec26-d6aa-4493-85c7-c647ed519110	profile	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect built-in scope: profile	openid-connect
499cfcc7-8331-45dd-a88b-c6231ea3220a	email	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect built-in scope: email	openid-connect
2c0ed2c7-9687-4f6d-a759-1d24e61629af	address	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect built-in scope: address	openid-connect
11dbd67d-4ca0-4530-9189-306e07e1dd3e	phone	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect built-in scope: phone	openid-connect
871d7428-9633-4d5e-9eb2-fc6bf327f482	roles	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect scope for add user roles to the access token	openid-connect
c8537f7f-9331-4e3b-b00a-5ddd99090e4a	web-origins	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect scope for add allowed web origins to the access token	openid-connect
cee7c969-b9b9-4950-b20c-4a9e8a8abf35	microprofile-jwt	91b6368f-f02a-4e5b-8d27-20da1c2372ce	Microprofile - JWT built-in scope	openid-connect
680c65ca-f619-4a7b-8f5b-8c0305a67977	acr	91b6368f-f02a-4e5b-8d27-20da1c2372ce	OpenID Connect scope for add acr (authentication context class reference) to the token	openid-connect
\.


--
-- TOC entry 4158 (class 0 OID 17152)
-- Dependencies: 227
-- Data for Name: client_scope_attributes; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_scope_attributes (scope_id, value, name) FROM stdin;
ce4ad9cf-f539-4a87-95b3-f8acb3049f30	true	display.on.consent.screen
ce4ad9cf-f539-4a87-95b3-f8acb3049f30	${offlineAccessScopeConsentText}	consent.screen.text
381f4fba-f8b9-438e-9b70-9bb069aa51d5	true	display.on.consent.screen
381f4fba-f8b9-438e-9b70-9bb069aa51d5	${samlRoleListScopeConsentText}	consent.screen.text
3598bb04-1a67-452f-b34d-a5c36dd4eb53	true	display.on.consent.screen
3598bb04-1a67-452f-b34d-a5c36dd4eb53	${profileScopeConsentText}	consent.screen.text
3598bb04-1a67-452f-b34d-a5c36dd4eb53	true	include.in.token.scope
7160e6ff-ed27-4ac7-846f-98ebd10151f4	true	display.on.consent.screen
7160e6ff-ed27-4ac7-846f-98ebd10151f4	${emailScopeConsentText}	consent.screen.text
7160e6ff-ed27-4ac7-846f-98ebd10151f4	true	include.in.token.scope
c6422b16-9a88-49e7-858c-f9c1ceff2626	true	display.on.consent.screen
c6422b16-9a88-49e7-858c-f9c1ceff2626	${addressScopeConsentText}	consent.screen.text
c6422b16-9a88-49e7-858c-f9c1ceff2626	true	include.in.token.scope
d546d0c6-e9c3-480a-b23a-ca089a8c56c4	true	display.on.consent.screen
d546d0c6-e9c3-480a-b23a-ca089a8c56c4	${phoneScopeConsentText}	consent.screen.text
d546d0c6-e9c3-480a-b23a-ca089a8c56c4	true	include.in.token.scope
4a13fdd6-8e1e-4143-b515-fa89eebba815	true	display.on.consent.screen
4a13fdd6-8e1e-4143-b515-fa89eebba815	${rolesScopeConsentText}	consent.screen.text
4a13fdd6-8e1e-4143-b515-fa89eebba815	false	include.in.token.scope
76f71b6c-c13c-4fb2-a13a-26bf7ae62391	false	display.on.consent.screen
76f71b6c-c13c-4fb2-a13a-26bf7ae62391		consent.screen.text
76f71b6c-c13c-4fb2-a13a-26bf7ae62391	false	include.in.token.scope
72ee10f6-18b1-4564-997e-429dafbf100e	false	display.on.consent.screen
72ee10f6-18b1-4564-997e-429dafbf100e	true	include.in.token.scope
d32ceed5-4174-4c10-80bc-201999be4f35	false	display.on.consent.screen
d32ceed5-4174-4c10-80bc-201999be4f35	false	include.in.token.scope
c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	true	display.on.consent.screen
c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	${offlineAccessScopeConsentText}	consent.screen.text
8aa2ed33-fe05-404b-b425-fe52206731db	true	display.on.consent.screen
8aa2ed33-fe05-404b-b425-fe52206731db	${samlRoleListScopeConsentText}	consent.screen.text
c691ec26-d6aa-4493-85c7-c647ed519110	true	display.on.consent.screen
c691ec26-d6aa-4493-85c7-c647ed519110	${profileScopeConsentText}	consent.screen.text
c691ec26-d6aa-4493-85c7-c647ed519110	true	include.in.token.scope
499cfcc7-8331-45dd-a88b-c6231ea3220a	true	display.on.consent.screen
499cfcc7-8331-45dd-a88b-c6231ea3220a	${emailScopeConsentText}	consent.screen.text
499cfcc7-8331-45dd-a88b-c6231ea3220a	true	include.in.token.scope
2c0ed2c7-9687-4f6d-a759-1d24e61629af	true	display.on.consent.screen
2c0ed2c7-9687-4f6d-a759-1d24e61629af	${addressScopeConsentText}	consent.screen.text
2c0ed2c7-9687-4f6d-a759-1d24e61629af	true	include.in.token.scope
11dbd67d-4ca0-4530-9189-306e07e1dd3e	true	display.on.consent.screen
11dbd67d-4ca0-4530-9189-306e07e1dd3e	${phoneScopeConsentText}	consent.screen.text
11dbd67d-4ca0-4530-9189-306e07e1dd3e	true	include.in.token.scope
871d7428-9633-4d5e-9eb2-fc6bf327f482	true	display.on.consent.screen
871d7428-9633-4d5e-9eb2-fc6bf327f482	${rolesScopeConsentText}	consent.screen.text
871d7428-9633-4d5e-9eb2-fc6bf327f482	false	include.in.token.scope
c8537f7f-9331-4e3b-b00a-5ddd99090e4a	false	display.on.consent.screen
c8537f7f-9331-4e3b-b00a-5ddd99090e4a		consent.screen.text
c8537f7f-9331-4e3b-b00a-5ddd99090e4a	false	include.in.token.scope
cee7c969-b9b9-4950-b20c-4a9e8a8abf35	false	display.on.consent.screen
cee7c969-b9b9-4950-b20c-4a9e8a8abf35	true	include.in.token.scope
680c65ca-f619-4a7b-8f5b-8c0305a67977	false	display.on.consent.screen
680c65ca-f619-4a7b-8f5b-8c0305a67977	false	include.in.token.scope
\.


--
-- TOC entry 4159 (class 0 OID 17157)
-- Dependencies: 228
-- Data for Name: client_scope_client; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_scope_client (client_id, scope_id, default_scope) FROM stdin;
fbf96de2-0cba-41c0-a16e-a72847b30ec7	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
fbf96de2-0cba-41c0-a16e-a72847b30ec7	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
fbf96de2-0cba-41c0-a16e-a72847b30ec7	d32ceed5-4174-4c10-80bc-201999be4f35	t
fbf96de2-0cba-41c0-a16e-a72847b30ec7	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
fbf96de2-0cba-41c0-a16e-a72847b30ec7	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
fbf96de2-0cba-41c0-a16e-a72847b30ec7	72ee10f6-18b1-4564-997e-429dafbf100e	f
fbf96de2-0cba-41c0-a16e-a72847b30ec7	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
fbf96de2-0cba-41c0-a16e-a72847b30ec7	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
fbf96de2-0cba-41c0-a16e-a72847b30ec7	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
2df1bef9-57cf-4b20-8103-f80c0fced836	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
2df1bef9-57cf-4b20-8103-f80c0fced836	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
2df1bef9-57cf-4b20-8103-f80c0fced836	d32ceed5-4174-4c10-80bc-201999be4f35	t
2df1bef9-57cf-4b20-8103-f80c0fced836	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
2df1bef9-57cf-4b20-8103-f80c0fced836	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
2df1bef9-57cf-4b20-8103-f80c0fced836	72ee10f6-18b1-4564-997e-429dafbf100e	f
2df1bef9-57cf-4b20-8103-f80c0fced836	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
2df1bef9-57cf-4b20-8103-f80c0fced836	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
2df1bef9-57cf-4b20-8103-f80c0fced836	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
91affa78-ed4c-4030-8b3f-6048c25d1117	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
91affa78-ed4c-4030-8b3f-6048c25d1117	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
91affa78-ed4c-4030-8b3f-6048c25d1117	d32ceed5-4174-4c10-80bc-201999be4f35	t
91affa78-ed4c-4030-8b3f-6048c25d1117	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
91affa78-ed4c-4030-8b3f-6048c25d1117	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
91affa78-ed4c-4030-8b3f-6048c25d1117	72ee10f6-18b1-4564-997e-429dafbf100e	f
91affa78-ed4c-4030-8b3f-6048c25d1117	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
91affa78-ed4c-4030-8b3f-6048c25d1117	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
91affa78-ed4c-4030-8b3f-6048c25d1117	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
906251b3-a204-4f52-a3d2-91730c88c912	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
906251b3-a204-4f52-a3d2-91730c88c912	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
906251b3-a204-4f52-a3d2-91730c88c912	d32ceed5-4174-4c10-80bc-201999be4f35	t
906251b3-a204-4f52-a3d2-91730c88c912	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
906251b3-a204-4f52-a3d2-91730c88c912	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
906251b3-a204-4f52-a3d2-91730c88c912	72ee10f6-18b1-4564-997e-429dafbf100e	f
906251b3-a204-4f52-a3d2-91730c88c912	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
906251b3-a204-4f52-a3d2-91730c88c912	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
906251b3-a204-4f52-a3d2-91730c88c912	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
a3527544-6fee-43dc-ada4-6a837c417f79	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
a3527544-6fee-43dc-ada4-6a837c417f79	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
a3527544-6fee-43dc-ada4-6a837c417f79	d32ceed5-4174-4c10-80bc-201999be4f35	t
a3527544-6fee-43dc-ada4-6a837c417f79	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
a3527544-6fee-43dc-ada4-6a837c417f79	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
a3527544-6fee-43dc-ada4-6a837c417f79	72ee10f6-18b1-4564-997e-429dafbf100e	f
a3527544-6fee-43dc-ada4-6a837c417f79	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
a3527544-6fee-43dc-ada4-6a837c417f79	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
a3527544-6fee-43dc-ada4-6a837c417f79	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	d32ceed5-4174-4c10-80bc-201999be4f35	t
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	72ee10f6-18b1-4564-997e-429dafbf100e	f
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
5c160694-36da-4b50-b5d4-40a850a0742e	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
5c160694-36da-4b50-b5d4-40a850a0742e	c691ec26-d6aa-4493-85c7-c647ed519110	t
5c160694-36da-4b50-b5d4-40a850a0742e	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
5c160694-36da-4b50-b5d4-40a850a0742e	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
5c160694-36da-4b50-b5d4-40a850a0742e	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
5c160694-36da-4b50-b5d4-40a850a0742e	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
5c160694-36da-4b50-b5d4-40a850a0742e	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
5c160694-36da-4b50-b5d4-40a850a0742e	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
5c160694-36da-4b50-b5d4-40a850a0742e	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
4801f7db-6f2d-405c-9bf8-2690514d6546	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
4801f7db-6f2d-405c-9bf8-2690514d6546	c691ec26-d6aa-4493-85c7-c647ed519110	t
4801f7db-6f2d-405c-9bf8-2690514d6546	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
4801f7db-6f2d-405c-9bf8-2690514d6546	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
4801f7db-6f2d-405c-9bf8-2690514d6546	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
4801f7db-6f2d-405c-9bf8-2690514d6546	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
4801f7db-6f2d-405c-9bf8-2690514d6546	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
4801f7db-6f2d-405c-9bf8-2690514d6546	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
4801f7db-6f2d-405c-9bf8-2690514d6546	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
06d0491e-62b5-4df2-b8a3-edc7c37d4941	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
06d0491e-62b5-4df2-b8a3-edc7c37d4941	c691ec26-d6aa-4493-85c7-c647ed519110	t
06d0491e-62b5-4df2-b8a3-edc7c37d4941	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
06d0491e-62b5-4df2-b8a3-edc7c37d4941	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
06d0491e-62b5-4df2-b8a3-edc7c37d4941	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
06d0491e-62b5-4df2-b8a3-edc7c37d4941	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
06d0491e-62b5-4df2-b8a3-edc7c37d4941	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
06d0491e-62b5-4df2-b8a3-edc7c37d4941	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
06d0491e-62b5-4df2-b8a3-edc7c37d4941	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
9966846b-a7aa-4faf-b259-3ef55d70fd39	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
9966846b-a7aa-4faf-b259-3ef55d70fd39	c691ec26-d6aa-4493-85c7-c647ed519110	t
9966846b-a7aa-4faf-b259-3ef55d70fd39	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
9966846b-a7aa-4faf-b259-3ef55d70fd39	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
9966846b-a7aa-4faf-b259-3ef55d70fd39	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
9966846b-a7aa-4faf-b259-3ef55d70fd39	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
9966846b-a7aa-4faf-b259-3ef55d70fd39	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
9966846b-a7aa-4faf-b259-3ef55d70fd39	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
9966846b-a7aa-4faf-b259-3ef55d70fd39	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
16b5819e-8457-41ad-814a-a7569640bb50	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
16b5819e-8457-41ad-814a-a7569640bb50	c691ec26-d6aa-4493-85c7-c647ed519110	t
16b5819e-8457-41ad-814a-a7569640bb50	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
16b5819e-8457-41ad-814a-a7569640bb50	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
16b5819e-8457-41ad-814a-a7569640bb50	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
16b5819e-8457-41ad-814a-a7569640bb50	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
16b5819e-8457-41ad-814a-a7569640bb50	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
16b5819e-8457-41ad-814a-a7569640bb50	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
16b5819e-8457-41ad-814a-a7569640bb50	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	c691ec26-d6aa-4493-85c7-c647ed519110	t
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
3b4c345b-bc78-41d3-b010-de6e5eef0a67	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
3b4c345b-bc78-41d3-b010-de6e5eef0a67	c691ec26-d6aa-4493-85c7-c647ed519110	t
3b4c345b-bc78-41d3-b010-de6e5eef0a67	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
3b4c345b-bc78-41d3-b010-de6e5eef0a67	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
3b4c345b-bc78-41d3-b010-de6e5eef0a67	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
3b4c345b-bc78-41d3-b010-de6e5eef0a67	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
3b4c345b-bc78-41d3-b010-de6e5eef0a67	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
3b4c345b-bc78-41d3-b010-de6e5eef0a67	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
3b4c345b-bc78-41d3-b010-de6e5eef0a67	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
\.


--
-- TOC entry 4160 (class 0 OID 17163)
-- Dependencies: 229
-- Data for Name: client_scope_role_mapping; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_scope_role_mapping (scope_id, role_id) FROM stdin;
ce4ad9cf-f539-4a87-95b3-f8acb3049f30	4937246f-8c4b-49da-af40-69c64b20bf3f
c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	592ece23-9866-4e4b-9c75-b8443176c72a
\.


--
-- TOC entry 4161 (class 0 OID 17166)
-- Dependencies: 230
-- Data for Name: client_session; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_session (id, client_id, redirect_uri, state, "timestamp", session_id, auth_method, realm_id, auth_user_id, current_action) FROM stdin;
\.


--
-- TOC entry 4162 (class 0 OID 17171)
-- Dependencies: 231
-- Data for Name: client_session_auth_status; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_session_auth_status (authenticator, status, client_session) FROM stdin;
\.


--
-- TOC entry 4163 (class 0 OID 17174)
-- Dependencies: 232
-- Data for Name: client_session_note; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_session_note (name, value, client_session) FROM stdin;
\.


--
-- TOC entry 4164 (class 0 OID 17179)
-- Dependencies: 233
-- Data for Name: client_session_prot_mapper; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_session_prot_mapper (protocol_mapper_id, client_session) FROM stdin;
\.


--
-- TOC entry 4165 (class 0 OID 17182)
-- Dependencies: 234
-- Data for Name: client_session_role; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_session_role (role_id, client_session) FROM stdin;
\.


--
-- TOC entry 4166 (class 0 OID 17185)
-- Dependencies: 235
-- Data for Name: client_user_session_note; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.client_user_session_note (name, value, client_session) FROM stdin;
\.


--
-- TOC entry 4167 (class 0 OID 17190)
-- Dependencies: 236
-- Data for Name: component; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.component (id, name, parent_id, provider_id, provider_type, realm_id, sub_type) FROM stdin;
71b949b9-0bea-42a0-b2f4-527562889416	Trusted Hosts	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	trusted-hosts	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
b4128335-63f0-4f72-bf05-1a85e0668d47	Consent Required	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	consent-required	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
260d0112-cf07-4355-9f1b-7e6adefe2cc7	Full Scope Disabled	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	scope	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
e1771f08-8495-4d09-bc92-677e3f61d6b6	Max Clients Limit	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	max-clients	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
90a01297-67dc-4603-b4fe-c39ed18aa8de	Allowed Protocol Mapper Types	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	allowed-protocol-mappers	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
8f9aef32-8b7d-4637-9aee-de0f8d25743d	Allowed Client Scopes	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	allowed-client-templates	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	anonymous
86f0aa21-4279-4468-8f9a-c239a0b6903a	Allowed Protocol Mapper Types	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	allowed-protocol-mappers	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	authenticated
6d352c19-9758-4d4e-ae06-3188dab89e8f	Allowed Client Scopes	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	allowed-client-templates	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	authenticated
8fd032b2-0989-4b19-89a2-db56c56ab05a	rsa-generated	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	rsa-generated	org.keycloak.keys.KeyProvider	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N
27d893d7-652c-45ab-91cf-2b756f9ac4e2	rsa-enc-generated	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	rsa-enc-generated	org.keycloak.keys.KeyProvider	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N
c916e47e-b297-488f-aebf-de1bdf7c5a8c	hmac-generated	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	hmac-generated	org.keycloak.keys.KeyProvider	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N
58f3b821-e9d7-4546-a009-7288cdb7bb44	aes-generated	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	aes-generated	org.keycloak.keys.KeyProvider	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N
7dd20768-4058-4ce0-ab22-0ca654a2ce06	rsa-generated	91b6368f-f02a-4e5b-8d27-20da1c2372ce	rsa-generated	org.keycloak.keys.KeyProvider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N
cac5aac4-0ec3-45fc-8510-5b09da9295d6	rsa-enc-generated	91b6368f-f02a-4e5b-8d27-20da1c2372ce	rsa-enc-generated	org.keycloak.keys.KeyProvider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N
bfb7a32c-bd2d-4b97-a4f5-f6c41c780b49	hmac-generated	91b6368f-f02a-4e5b-8d27-20da1c2372ce	hmac-generated	org.keycloak.keys.KeyProvider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N
25ccbd67-c3d9-4f9a-ab2a-013cc3cbf5ed	aes-generated	91b6368f-f02a-4e5b-8d27-20da1c2372ce	aes-generated	org.keycloak.keys.KeyProvider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N
31897337-0984-445a-aaf6-8fd0134a4e64	Trusted Hosts	91b6368f-f02a-4e5b-8d27-20da1c2372ce	trusted-hosts	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
c47b3ba7-0ab1-488b-9280-ef9a08de9df8	Consent Required	91b6368f-f02a-4e5b-8d27-20da1c2372ce	consent-required	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
1dc69a32-82c5-4f25-b4b3-82acea50df7e	Full Scope Disabled	91b6368f-f02a-4e5b-8d27-20da1c2372ce	scope	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
499f62a8-214f-48c6-a8d9-5a549d1c8393	Max Clients Limit	91b6368f-f02a-4e5b-8d27-20da1c2372ce	max-clients	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
1f0af9a3-4624-48c4-aca1-1f328f43bd29	Allowed Protocol Mapper Types	91b6368f-f02a-4e5b-8d27-20da1c2372ce	allowed-protocol-mappers	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
34eed89e-7f03-4ede-a3b4-b116745a3d47	Allowed Client Scopes	91b6368f-f02a-4e5b-8d27-20da1c2372ce	allowed-client-templates	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	anonymous
c75f1b01-9465-4e32-bf00-873175fde166	Allowed Protocol Mapper Types	91b6368f-f02a-4e5b-8d27-20da1c2372ce	allowed-protocol-mappers	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	authenticated
d7fabe09-5139-41d9-aff8-44e5e364c94c	Allowed Client Scopes	91b6368f-f02a-4e5b-8d27-20da1c2372ce	allowed-client-templates	org.keycloak.services.clientregistration.policy.ClientRegistrationPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	authenticated
53f049f8-20bc-4d65-a117-bea2281336f9	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	declarative-user-profile	org.keycloak.userprofile.UserProfileProvider	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N
\.


--
-- TOC entry 4168 (class 0 OID 17195)
-- Dependencies: 237
-- Data for Name: component_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.component_config (id, component_id, name, value) FROM stdin;
cf315bad-159d-4b3f-9539-fff7489f4b2c	6d352c19-9758-4d4e-ae06-3188dab89e8f	allow-default-scopes	true
fbf3f65b-5f39-4832-9f72-a9c7b0e2bce9	e1771f08-8495-4d09-bc92-677e3f61d6b6	max-clients	200
a2f6e832-7e59-4edc-8aee-f0a102ed816a	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	oidc-address-mapper
1d1058cc-7a33-458d-a563-642c1a8c770b	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	oidc-full-name-mapper
f13a2409-5752-49e2-a923-d7c01d41e276	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	saml-user-property-mapper
fc8fc0c7-1d97-472b-94ee-0432a08f9e1a	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	oidc-usermodel-property-mapper
10c69862-df53-4d24-9b51-73ef0f394936	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	saml-user-attribute-mapper
88e2123c-50db-4869-a096-3def794e2cd7	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	oidc-sha256-pairwise-sub-mapper
bae3a521-2f95-499c-b251-e459c397ff68	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	saml-role-list-mapper
98a68270-9a67-40f2-8135-70686ca5fae7	86f0aa21-4279-4468-8f9a-c239a0b6903a	allowed-protocol-mapper-types	oidc-usermodel-attribute-mapper
52f145de-d278-410d-a9ae-3dc9cce2e1ff	71b949b9-0bea-42a0-b2f4-527562889416	client-uris-must-match	true
87d2398d-4383-4511-8a70-313e33b3e95b	71b949b9-0bea-42a0-b2f4-527562889416	host-sending-registration-request-must-match	true
92e88348-3f9d-45ce-842f-734b4ec1c631	8f9aef32-8b7d-4637-9aee-de0f8d25743d	allow-default-scopes	true
0eb5f1ed-6d9c-42f5-aa65-6d9e847710cf	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	saml-user-property-mapper
06eb0579-defe-436b-b1d6-268b1796e92c	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	oidc-address-mapper
609a06a6-f656-4375-b80c-6c7305fb60c8	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	saml-user-attribute-mapper
dcceca45-c065-4d74-b9ba-fa73c59b4e39	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	oidc-usermodel-attribute-mapper
793539d6-cbfe-4c10-8c17-6a9d3aa3143d	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	oidc-usermodel-property-mapper
6d750379-e611-4e13-b472-6d8a7d621eb1	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	saml-role-list-mapper
24a3b506-ef93-4c0c-8519-4661e9a90071	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	oidc-sha256-pairwise-sub-mapper
15b59e24-60dc-4243-914b-237d949bb26c	90a01297-67dc-4603-b4fe-c39ed18aa8de	allowed-protocol-mapper-types	oidc-full-name-mapper
feb40e3e-fc8b-4fd6-8ccd-2518922cd9cf	c916e47e-b297-488f-aebf-de1bdf7c5a8c	secret	pPB_Mop9L_F3iEJI2rb7NTjWTqOLUXIeyY5ICiqZfTbW-wBhsfuXO8-sPR9KkYsL87KtnOwLcS-OzBtON6Is3w
aa1f052c-fa12-4103-90d2-45fc6d87f80c	c916e47e-b297-488f-aebf-de1bdf7c5a8c	priority	100
250674f2-4593-4bad-97a9-8545ef672c5a	c916e47e-b297-488f-aebf-de1bdf7c5a8c	kid	2383801c-a0ed-43e3-8bc9-d4520e772448
27cc7446-dc86-4f57-a0d6-e5f3e12487ea	c916e47e-b297-488f-aebf-de1bdf7c5a8c	algorithm	HS256
17196c9a-3982-4883-9ecd-d45e183d3dc8	8fd032b2-0989-4b19-89a2-db56c56ab05a	privateKey	MIIEpAIBAAKCAQEAymVD5DfWM7iRTUqCUDKGmuBNRQOTnlDr0jCRjxM5IH9Qd4YKVr8bFINtbtHJWM0CnBuTv9QmTfTbzNszB2xLXVcNVGHuApQTRLaBmxTCUukFk/WkGdqBaGBFAXG9oxqeYeV+j8f+JkXWhrVCSgY3ET894uUJf32Qa3SJQL8G7HKGdXG3UZeRhRMTeAbonwPeHL0aMNdiLLkpq5NaGfeTtIONh5hOvovni2fUbe+UHN53S5m2W5YkV3dqYlq/paQSa1eGo4qzzh3syeK1oFsBttqiD4xGk6edthUu76A9AFIRLYaXb5F3mIZafDolWhxqdJC9/P8CQd9dLn83xw2bbwIDAQABAoIBAA9P56SBnZjZIFO5d4VrZSfyIKEVhbAHDZL1LgtQgtRqErjlhle3apbmiztvRK04CWKtFW8AX7YrIwvrE3++xNmMHKE4gsy6zisMfF6ytzGVmTXvR28rSvoOD8/C/qazJ1i0XPBcyuYIsj5hF+GeJGwPcvZSVKHKv/KD5Qm7H2Ijn3rP23apC2AlyLcC+upt694jh+D+76NEXsmWPU3sDDxiuMtz9fH3yNmwb0dNcrlFrNoy7hDFlj4YLGgHS331hxeVUSN1Zs6cKn/g/BhGZzI/n5E6gTaHjxKRkbaAg4cbkpnDiIEkgPfmJIL+C+ve6t01qmtemGLp60J1GNtErykCgYEA75Aqz/D1NlT37UFmXo0mtZ0/iee6fN/wAqzHNWruhFQvOx39xY+T05icpy7MytG78Rd1D96FZem1bNcnbJRDYv2t555V+4IZIEKLo9Ve804aFq+A6qgbqAKviGahewKcbNLauNa302rYaC/IRL62SdUjhlW/eOOUGeAvttZK4EkCgYEA2EhDjzBrCg43946mSpwxxIbacKapkZpEipZGk7ONXhNSjGuuesyOI3KuEz8L9q8QsAPPRZUDyJLcFOwwe9F3AT38MfEwF/8JbnqLd/5d/IcwnNE1mNgVqmXFCOG9I/2rgLXzJp1Xet6Hz/Bszf96iSddDvuSMd5tx084tYsPjfcCgYBAj7vZ+ng7Qj7mw99Qz/2EqHI9OiQ6DyfhsKqnLMBHDWEFL5n6qi0Os2xUafprFobt/IJh2nhc9NUeFgXb70ER5of9ieBmPbODzCtR5ekG7R9+yaGWm+OILeEcg3w1aIi7kz+63LMB2SOlQGtai4MY9sXyKB3H+J0rNA3n2myncQKBgQCYo4dqitVAJ4DAKeCaT1mgRTvsvPJ3W9R7qkrs+o8Okbx0dZqR98NoqQrJcnlTA4JXdpjVlrEw4NSJv5cIC3BdZA2UgY9boBZb7gh4CwDxs8dPJScaU4YW1/QSrJ37xI9BKygLXIfcoyheTGO9jkxAd5Npe4pVv5DiVLrFBPtZSQKBgQDH64bC2Jkrtmwy7sK39EeQQW9VTTjl1aygq7lZL5j8FxmkGY+IbUDsAsnncoqDFgKto665uIku4Ju4hMAPpmjWnGsMLRDIov9o9IpfBO63Hzk9f96m/tdELmgDAZ5wFfp3Ml/7hPkRt0jyFswymO7ZRe3ESTKcc333rOWcYmOUQg==
b3049e35-fd76-48d6-8c09-bd7bee05b0a9	8fd032b2-0989-4b19-89a2-db56c56ab05a	keyUse	SIG
cdf15372-d501-4e44-858b-47d1443fa30d	8fd032b2-0989-4b19-89a2-db56c56ab05a	certificate	MIICmzCCAYMCBgGLrsz6pzANBgkqhkiG9w0BAQsFADARMQ8wDQYDVQQDDAZtYXN0ZXIwHhcNMjMxMTA4MTE1NzMxWhcNMzMxMTA4MTE1OTExWjARMQ8wDQYDVQQDDAZtYXN0ZXIwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQDKZUPkN9YzuJFNSoJQMoaa4E1FA5OeUOvSMJGPEzkgf1B3hgpWvxsUg21u0clYzQKcG5O/1CZN9NvM2zMHbEtdVw1UYe4ClBNEtoGbFMJS6QWT9aQZ2oFoYEUBcb2jGp5h5X6Px/4mRdaGtUJKBjcRPz3i5Ql/fZBrdIlAvwbscoZ1cbdRl5GFExN4BuifA94cvRow12IsuSmrk1oZ95O0g42HmE6+i+eLZ9Rt75Qc3ndLmbZbliRXd2piWr+lpBJrV4ajirPOHezJ4rWgWwG22qIPjEaTp522FS7voD0AUhEthpdvkXeYhlp8OiVaHGp0kL38/wJB310ufzfHDZtvAgMBAAEwDQYJKoZIhvcNAQELBQADggEBAIiAW81hHuZ3llYLT3qg+mAhBL0miaVTy6TcDFNng2q0+2FdzGXeXV1xAp3KGE9cVeOBIzLKdTkZUGZkFl7loxTpHcB3MylDAKZN2tczbD+iPrOpJEZ2OCFyAFSIJzFJyT5kx5BOfmEoocWhdqdGhEW//ByD9GJ4AWwM/vd6VKB5x2yIhHLc2f/K+ZDlMhhG7iK6kozbYHnQZa4XZTEe1DvlvEBgDMmw1AxuHhnhHpR3DIbCDwrjiE2y08aKchqocpG9Fnffj9xV8fiwF8rsyEOS1mMU+rasbe9O68ZdKA6cEfH67jEFS0+vUR9MlZSvWYTnnYbLCkKKDFpduwZ5uU0=
fe160cae-3ea8-4a5a-b031-886c250c0946	8fd032b2-0989-4b19-89a2-db56c56ab05a	priority	100
76213473-962e-4f56-b942-34727dffeff6	27d893d7-652c-45ab-91cf-2b756f9ac4e2	certificate	MIICmzCCAYMCBgGLrsz7bjANBgkqhkiG9w0BAQsFADARMQ8wDQYDVQQDDAZtYXN0ZXIwHhcNMjMxMTA4MTE1NzMxWhcNMzMxMTA4MTE1OTExWjARMQ8wDQYDVQQDDAZtYXN0ZXIwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCd+NGYXmPjCn035wfhkIuoMrzz3rABRMAMNnyorNvZDrBYhVNucvDj/el4cAqdLhTRG3byfoYMm6GU20bvOywk+R/wOHbHTLRZqyPdGpu0dxZCW0XMdpylSrJWmFp+3MTWdBj4HlKxPUHpNMbxRSH29mguX0bU9vZtxTf5TvduWJM0m5anm994KwPfN0JoAWEuyruqugakQPTz3OMia2iYw26A+p6btDpfp4/j62YYFM8mkvzcxCZoXghff7WU/cg2EiJK2N7mAZE5jUuxvrY/IgdNnKYerhvEyxktE+ZaAAd3MZZ7wn+EEPzyNuWmS9lovSx4cjfVECGmPJA6zLmbAgMBAAEwDQYJKoZIhvcNAQELBQADggEBAJlvkS8qlfEnPZCDTeGmeIB0q2aAPpEuXYJ0whYIHqcpUSoesTX9wzJczw3H9s8bjKokHIeE6m++MovW0wMrRPV26TVFCUflbnM/lxAChsMX/TMpsOt2lFyEReNxiTyCjqkMA+W3XnKKkM20O8EWrcvgUic3Td85GUpHzLQrYohFAPxDT4sGBlEfQglGhsCAq9gDJnF5AKUuCb/cspl7ijd1JRi3MIfGnNMjxPkf4POmjkDuMwI5Bb0uMB8hbrEXzai6jbGvOTeMBDOLLY/zOb+rkDS1obbwCdVR6fQwrH66kPzKkJFWi2w29TP2Q/n77GG7JXDWm+FldoFvJYRYQ5Y=
d7650fde-5cbd-4a16-ae0e-05b121fd0ab6	27d893d7-652c-45ab-91cf-2b756f9ac4e2	privateKey	MIIEowIBAAKCAQEAnfjRmF5j4wp9N+cH4ZCLqDK8896wAUTADDZ8qKzb2Q6wWIVTbnLw4/3peHAKnS4U0Rt28n6GDJuhlNtG7zssJPkf8Dh2x0y0Wasj3RqbtHcWQltFzHacpUqyVphaftzE1nQY+B5SsT1B6TTG8UUh9vZoLl9G1Pb2bcU3+U73bliTNJuWp5vfeCsD3zdCaAFhLsq7qroGpED089zjImtomMNugPqem7Q6X6eP4+tmGBTPJpL83MQmaF4IX3+1lP3INhIiStje5gGROY1Lsb62PyIHTZymHq4bxMsZLRPmWgAHdzGWe8J/hBD88jblpkvZaL0seHI31RAhpjyQOsy5mwIDAQABAoIBABF8oFb+5o0UytUMB1ykz5Ddl6UMmuxzsSlTmWu37C4+6K55M8nKLM2lfIQPLbLwjZqy25vu/Y/FD+yWdBJkuSJD9uZ0maa+NZ38yoozOSvk8tstl1sRgOLwky/wIDRi4+HewCose82QO7eWVrS73mKkLCwrR9VTRpF9f2YNo74xyy2qJsb9AQpW1O64K380R71t1ZE8HjjHMLkm+JRa4SYj0dN/PWR13mKbLuZnJkzT3bgUzr7DNKrx+Um0lYcUwT2zQ2lcdP1AHFahCiQgkGIn3/mbIZAb2QiFsBMK1KfUZI3BMp5lbE3jqNtk7+JUzpR5ZACJjs5QS72E3wRGxCECgYEA3KZcDMoCm7qTWu3k2LfUdAiIvvkJ9eYaibg+EDbEKPlRFiMPQc3uaXeKXbu/mYrToPJX9NZI2CmFv7rGcPahADF9pjs06i3lAb4/3yt/IIRUcqC5FB6akz9rgFf8i/ihndwjjEAFma1XClOyphmAC3Ch0KTOp4i9ceJf42MRZ1UCgYEAt0fQb/6uw/m6IFkreKALjtj+LRgymgz00nLqR0CZFJU/6JmKmJFu9IHFiQy3LxNdgkjX8COVfFNoG6C0lw/0gbt+SOVAvP+i1SkOob5407FiRzm93YrrK8WkXQF/iGVItXgI5fjUwEUbetzjjOEV7GmXyiNtkr/Q2YdVeyoNvS8CgYEA1J+W2lgb1VcgQiI2QUQ7/ShwJZ80Ivn+nrGlVNiBhH5jzfIw9Jdt48Hm2tZeFqZ5soF1kqCfh3XTxeNE8Hwov1fxnas2HWfmYxyizfpLQdliyybn0mR/Td9yRzYCThtkGguVUcQr4V/xHSl0YKz3/44k0DrQTQ7uh3y+LA8+KRUCgYAK+gUUwAcNe6ZXC6Ab4FHw4zQN1VYqfb4n4HQBgm/omKu0LYXsb0Fa6W7AL3/FFP7Tr7MnEaqBQKmKhgxqw6zcHDOLABfpedHxvDzBGRw5aXU+WMnzO7+r5nFalJ1juNUq8R5vT4DGZx0nNZV3OX/LoeNSWt7UHCLQ9Fb9Ql6CRwKBgE/5tS04TbwwePuNB9775LfID8FsdYsR6nnbSwOVCKZECgXq30b/2+AhKYc1HPRWf3FF71aDaOInbMPFsXk9JfsZedjaDtLox8uEkO+IhtGxTWacB0DM2YE3leZWEUuG0NmDWaD86ra9wPcXIgXv3hz53E9ORc46zyM+SQU5+woT
517f6bb6-db0c-43c7-92b7-022141869064	27d893d7-652c-45ab-91cf-2b756f9ac4e2	priority	100
287acf49-97dd-43c9-b3ed-c1ac61d8caba	27d893d7-652c-45ab-91cf-2b756f9ac4e2	keyUse	ENC
ad2032e1-5b33-4806-a0e1-b0eebe5dbca4	27d893d7-652c-45ab-91cf-2b756f9ac4e2	algorithm	RSA-OAEP
d6870cbf-6534-436d-83c6-31c21ef0dfff	58f3b821-e9d7-4546-a009-7288cdb7bb44	priority	100
2d9b7b06-e293-4ba2-9b0c-73bf1f154aa2	58f3b821-e9d7-4546-a009-7288cdb7bb44	kid	65797d64-4232-4e22-b354-f7f024152a01
b4c49579-9c15-48d3-b8e1-c3bca360e2fc	58f3b821-e9d7-4546-a009-7288cdb7bb44	secret	m-o-2gti8-ud95gvQN7zDg
edb6aff2-9017-4e47-a74b-6c6b5c6eb419	25ccbd67-c3d9-4f9a-ab2a-013cc3cbf5ed	priority	100
57345118-bb16-4628-afc6-c5e0a45f4e37	25ccbd67-c3d9-4f9a-ab2a-013cc3cbf5ed	kid	8e29626f-fc31-4f5e-9242-fdabd7131c75
d401a46f-c0a2-42e7-9bb5-61ef6339476b	25ccbd67-c3d9-4f9a-ab2a-013cc3cbf5ed	secret	vFbuWtYTbbhulUKiTYcHNw
aeb77a61-4ca3-4967-b13f-baea6ab78703	7dd20768-4058-4ce0-ab22-0ca654a2ce06	priority	100
81cfbb86-0f39-46e9-8391-21468afbaeae	7dd20768-4058-4ce0-ab22-0ca654a2ce06	certificate	MIICnTCCAYUCBgGL27Js6zANBgkqhkiG9w0BAQsFADASMRAwDgYDVQQDDAdld2FsbGV0MB4XDTIzMTExNzA1MTEyNVoXDTMzMTExNzA1MTMwNVowEjEQMA4GA1UEAwwHZXdhbGxldDCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAMg87epyRvmHITLM2JtfKJnlJ8BzTeWH74i6DlXmQ2lFlmBtFl254g1+sz7GIKscox/bMCfUeInlGr84YecrlpykRIxdfwajwNnOrGzgEcEOJZKC7YFHUWhAC1IgL62/4a3TOOh/pm/PKmDbeZERlWKYZZvMyQir130sF8j7LSKDNpGBYGROOCo4VRGZl65X87hCCWeI0YSvJRFuRnFJDd8OLd7yzjBphQFhEfwFWeTga7cMwaGxM69sAPWMEe86Cj0/Ml8ve6X0ciHNKih21GRtQj2bTT5lpShS1t3LDLZkBDRVP2l2Lq1pXhD6iVZPOlkfZKGKZR1zMiNYERS3VU0CAwEAATANBgkqhkiG9w0BAQsFAAOCAQEAaoWXc51G/04aSM4DRnvhD8nJhIjFsYuxn3+1qeFIEbt+rjYc4Z3XQeevC+08IZzP0v9NaGWNq0jCQY4OW2hhAk7ChNb6GYUDeM99P80RwMUmL+ILtL3eXp1JC11xsODIsWanVze4kJxI/Je95Xc+nJexKHZBUdZ13Pjrl6PYAIPDUomZipGxXWv7Jlg5y6YDEdq4DG6YptHK0+VwUYhs2TnJAVnUhpD2XNCVBZ5o97G8Qhq2VLwx9GAYmi8lqb/Ba4hrlcHk6fY524zJs07kNWymyDU6OtL5AhE6pGnn8JHdXFH4IfREjABigUJu/2lVICZ6d/sGzlqqIOcE1Bh9rQ==
05f083e5-b4e9-4eae-995a-175b1248f9e6	7dd20768-4058-4ce0-ab22-0ca654a2ce06	keyUse	SIG
4946df19-e817-498c-829f-a980e402eb7a	7dd20768-4058-4ce0-ab22-0ca654a2ce06	privateKey	MIIEowIBAAKCAQEAyDzt6nJG+YchMszYm18omeUnwHNN5YfviLoOVeZDaUWWYG0WXbniDX6zPsYgqxyjH9swJ9R4ieUavzhh5yuWnKREjF1/BqPA2c6sbOARwQ4lkoLtgUdRaEALUiAvrb/hrdM46H+mb88qYNt5kRGVYphlm8zJCKvXfSwXyPstIoM2kYFgZE44KjhVEZmXrlfzuEIJZ4jRhK8lEW5GcUkN3w4t3vLOMGmFAWER/AVZ5OBrtwzBobEzr2wA9YwR7zoKPT8yXy97pfRyIc0qKHbUZG1CPZtNPmWlKFLW3csMtmQENFU/aXYurWleEPqJVk86WR9koYplHXMyI1gRFLdVTQIDAQABAoIBABlhqcnASxFZqOJi12kYbpHVW4zYQM1BxiHnbaZDThOzw6w836spQwdxYkCohh8SffXth4Tg+JeIIDQRbk2Kd6iq5NqDBnU9wBYLzczuOSnmxGn2KStsMhw8FANIu6pzSmTJg6rq9VqyYJ2O7HGwUCaDiUuusWPlPmcqNeieuBmp3VN6KugCdq9UHmvKyn4s2gezewpP4urmH/uUl3hL/U8A3BrGeEjzv3RJhR6XayOueTpSJooxKZ2NrR7iYb5f3RZt/yrKiFigIn889AtJKnIBESqbrMm1KmSNHM/TV0EKiXU0PXE1eb8NRS5xVFBveLbRy9UpIIqod/HXL1X3qLECgYEA5UDlH8iDyAdmoS5fTccfnHutizumS1gkdQUlxClkwbwtgtPkL7U9g9EwAUIIJFVXqCC1YEYMknF4QPSfseCjaNup/NmOkN8ml5s17SvtTSth81Ju1Bq0QkIFam1t8bJu+bSfR9sRLypALV7Kx7bkOOWzZbHtS3SgwfcSeAjgRv0CgYEA35luCfseJxOcDR6Q4cCYsJZbEwllUz+rdPll7esevsoBZkuTpt+SJg8eYr+wYG5Vby38Mt5WTtzq5IL0C2lku2WKSBpnfn2J4F6PzYIevfiBpVp45L0bOuSnUcTpYSw5r0hN7xFf7CasKSG589hrbL6q6SCBVgkXoiPW7jXloJECgYEA37O5YJA6918xaCpl2PFrCTkuGOT12iOCP6XsOkPiC6HiDv1QdrU194CShUe3xix4wphYJD92WRfcLhYGFn6LNfDTKOXp1bfKYrmTn4DzqA+jHtnbR6FfMCBYRIfPdr+UxpjXrDg5xnpF8X/EA6mVfWe27I74bF6710mOfg67OskCgYA7BHJI7CEvSzu7MsAm9gDXSzhKtAYsjPeibll7DL4WuZbY+0XDm+slZIQuqE3ThgvCxq50dr7tHd5Z5j6n7G+MDucK1P1QI66KrCrkoV2f4sHFdTXHmipfxw5qxMCcx2GKZFk9qqZY3HRAfwhn1k20bDcMRWod3VSBlVgbk9pCIQKBgDGKBr20+w4XFanvPVHDQu17wSnIKbKhEcbsv2Wdy2Pt/jKsPzJayKv4pi9OXMEvZW8ge06HQD4hB+p5pxqNI/QtnUenmuGVJX8a9CJ0RxgB7y/0SUaK2Vz/U6oF8vku/eQ9P2U+8ry0r4lwy3/vywm/wEQRC1UqyQLWEd61Wjz0
3ed6a288-f887-4067-8f62-e39a957bc3bb	cac5aac4-0ec3-45fc-8510-5b09da9295d6	keyUse	ENC
fa76ee21-7559-4f0e-9643-1ce465c3e084	cac5aac4-0ec3-45fc-8510-5b09da9295d6	priority	100
17fcd952-15cc-4f52-97f1-edf13755fbfd	cac5aac4-0ec3-45fc-8510-5b09da9295d6	privateKey	MIIEpAIBAAKCAQEA4E7+2wqico1WsOqGEbX/wxvy5MUIHI1aOAROEDcVbj90ra0d7Ex5KFJsd7qdWOE0s94MuuX0MVuDXuYKOl3RVkRSvTfYpx7O6daYUtHS8ALjXeqzFWRcBFaCpKSBOGRy74lpqX6w6RrzgF1CjHDYrxpPWTiWBW/wDLuY0J1NT9BPgrQLMohnPnNdfntRqtdIn6pflsFLaFWIFdDrbwajcp/dCldoSNo93yi6azNN6gpkLWPZUkFozOEs52M1mRgAbsbzSCMjOnV+14mRXnQBCtfeDkM6jQohTIKbOE83TGyN49AOvKivVNZ7jPJJaGqvqCPzgX0PIOFDPJhB3eEUyQIDAQABAoIBABFeBG0Mwn2olFr/2ZAS/aHLbu/IEqP1TNQz/yBRx4LA/oV49y1l0WauFRBjHk40p6o6idVJuzG8ImyNVqLkwzHQ+fAFHCz6XW5tC1+0N8cWDikmJCYGnnpGgXiCdS/a1SxXQRtawBNYXxyj++RYU2qhWJ3xm+oBW/58Yu1aFJOWigiF5D0qJUjittVUCe55DJJ1kIBK2oBPPDWnDNJNdO6uTgBjygaVDDk/Ze78umj1hjep7V2U9MYfCPz4LZZSw7MdnR0ZtD6rpcykWyvkXfve20+jwgfH2jjA2K1cQ9Vt/k0AkdzZT4Lnp6jsCH+U/07KeXzOoyQv74z3xTyYw5UCgYEA87TAVzMcWrFXkiirKyHqPO8kl4iyIXxJ7x/RjDUXnqFzP9+vmSCVpgvBGAhfw3kG0iXUJ+athJ5/SFk09/asNX/sw+0OVSAzc3evs0dtSq8t/T14QSX0Ef7A1PN9CH7v5xlSmfFRJG5lUnSfT9MphfgyL5ldfTMF20DUcXFCW3UCgYEA65++KV5jkDA6i61AM4Z+IJafL3lDDNqqamnBpY/pvB+GaDvh5RwhfTXxFBHyDlxiBJ56Qzj8CqvWhFU2maGlhRcFQiaIiNCRQPOABikcYyChrvH19lxvMZEuVeRPwfhxH9+Fn5sdZ7Mpu0W4WOQymcl7xaIQ6qsYGV+UBuSELYUCgYEAqKGVxcDUCd1UnwoNBtd84ZUIWOJ5f7ok3pXBxaanJVjKCpSZSPfHFRJlFmAVA4knMxqB5uozfuS9Zi5z/HBvUMWn6xqJJFYXw/o5VXBDK75zsBtsroe4jwscGz4wckSDdAGNqn/UicTpz1hrNC0FOnI3J8CTdCJuFvyRA74/EFECgYBeXnRDDVLDBQ3ts03rVQpe8vR+hwqbs1hdlk3AiYsLlXS3eoRWxpWDGH+dkjJoHggD4ZUGJ2SKwZgBGD/t+Bfa3gV1IQm+AgqrANtdnEmKSh93eeEQ8qR2LbdpHy/yeBaWtWdHLVDxn4gvQRU8ROkfPtsbpHUyB6R3RRh8SjnGIQKBgQCl/mpyjErSvlcey0WP37nwXQPlgBaaVBGE9MfZN91j1X/75DwkHa/ZD3LbwNH+GyhLD8BicgIJ8cDkaXuymAiNnZ9bAWjto3RzqqahwiRbUL6QzGoat0m5AK90b3ZHEQKTNgpCSQc5lSNdC3KWrOaN0q00uPx60fgtkB1AZg4biw==
39241b1d-1759-4697-8a0b-3fb21844617d	cac5aac4-0ec3-45fc-8510-5b09da9295d6	certificate	MIICnTCCAYUCBgGL27JupjANBgkqhkiG9w0BAQsFADASMRAwDgYDVQQDDAdld2FsbGV0MB4XDTIzMTExNzA1MTEyNVoXDTMzMTExNzA1MTMwNVowEjEQMA4GA1UEAwwHZXdhbGxldDCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAOBO/tsKonKNVrDqhhG1/8Mb8uTFCByNWjgEThA3FW4/dK2tHexMeShSbHe6nVjhNLPeDLrl9DFbg17mCjpd0VZEUr032KcezunWmFLR0vAC413qsxVkXARWgqSkgThkcu+Jaal+sOka84BdQoxw2K8aT1k4lgVv8Ay7mNCdTU/QT4K0CzKIZz5zXX57UarXSJ+qX5bBS2hViBXQ628Go3Kf3QpXaEjaPd8oumszTeoKZC1j2VJBaMzhLOdjNZkYAG7G80gjIzp1fteJkV50AQrX3g5DOo0KIUyCmzhPN0xsjePQDryor1TWe4zySWhqr6gj84F9DyDhQzyYQd3hFMkCAwEAATANBgkqhkiG9w0BAQsFAAOCAQEAWQxI/G6aR5FRTP1AFT8IR2fHA4XLdUIAkCzNyGKgDycMR6VVTm4mRGCOu2VMor9qENY4kG65CT916Au3iZDTl/2ucdN9z3vRmijdVth0h3QY4GyFEEGvvvE0EDdmxvWDw2GgdOPsgDwsvcDZWCVvNGyMutnCFiowqbwjlGsvOIw/aokCh3Gs5+ofwTMbXAPj0M0Q6fxZgfmcoD2PmQSfwl/ofdJxlKOMOy+mxeJmTXv/NRkv+09HGPKIWfFACR5N3wdzac0g26KGc5SDrdl9le6vDQgWawIKQOouU4fqUsBAsauideZGSwiqrrtJagAn9MeMn6vFREtWRD4NSGYaEw==
b95c0b7e-028f-40f2-8045-47564c1c90c7	cac5aac4-0ec3-45fc-8510-5b09da9295d6	algorithm	RSA-OAEP
d870a019-fa10-42c0-9317-80dee345f663	bfb7a32c-bd2d-4b97-a4f5-f6c41c780b49	secret	3wzlbc-kblwf619Qk8s8siF6IuBWRLiMFVjZzvriznGj64Zo41n8xEY2-lEMlXITea-j13064D92TUADEhfd_A
35da7a0f-c90f-4723-a34c-aea48fd88cc9	bfb7a32c-bd2d-4b97-a4f5-f6c41c780b49	priority	100
2dac0e5f-1ae2-45eb-8221-f10e8d2dde4f	bfb7a32c-bd2d-4b97-a4f5-f6c41c780b49	algorithm	HS256
af579405-f479-4dae-9e8b-9f2696c23fd0	bfb7a32c-bd2d-4b97-a4f5-f6c41c780b49	kid	b025b493-c3cb-41b5-90d8-d3090f4d4f5d
dd6bfa2e-038f-4c9d-9b72-07d31e5ab373	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	saml-user-attribute-mapper
f6fb5025-4fdf-4b76-a1fc-e7b27b250ef7	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	oidc-address-mapper
0f2f6d66-37e4-432b-8c15-ca425762e2b5	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	saml-role-list-mapper
e325555d-168c-40dd-a5e3-670c88fdc2e2	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	oidc-sha256-pairwise-sub-mapper
017c7222-2cad-49ed-b2db-9a123e4e9d54	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	oidc-usermodel-attribute-mapper
c8d911d4-5f70-4af7-993b-b66d11b909ab	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	saml-user-property-mapper
0d746779-98e6-4e6c-95c7-c8b77b5983a8	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	oidc-full-name-mapper
56eab94d-2f73-40f6-be49-93100961dbb3	1f0af9a3-4624-48c4-aca1-1f328f43bd29	allowed-protocol-mapper-types	oidc-usermodel-property-mapper
83738339-ee2a-46d5-b820-99f040d1f9a5	d7fabe09-5139-41d9-aff8-44e5e364c94c	allow-default-scopes	true
c8b9d0a8-ab05-4dc3-8a80-d021e582ad88	34eed89e-7f03-4ede-a3b4-b116745a3d47	allow-default-scopes	true
77b2649c-ee61-40d3-aee3-f6900c1230c9	499f62a8-214f-48c6-a8d9-5a549d1c8393	max-clients	200
5b767323-bc8d-4c55-bd7e-1fbd94523a19	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	oidc-usermodel-property-mapper
d57dc69b-dd82-4bac-a964-73e906de0d4c	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	oidc-sha256-pairwise-sub-mapper
dc80e437-2d3e-4fee-9c17-f57dc96cb608	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	oidc-usermodel-attribute-mapper
42c3c40c-34fb-4859-8b57-12c2156f6205	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	saml-user-attribute-mapper
fc18bf1e-ed7f-4c1c-ad64-2d914fbe8e1d	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	saml-role-list-mapper
fb35c5f8-9076-49f0-9be5-20f7ae5a8060	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	saml-user-property-mapper
7f967a46-bbe2-48cf-a7c7-48d702b694c7	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	oidc-full-name-mapper
bb1a0886-3c60-405f-93e5-dc663c6aacf7	c75f1b01-9465-4e32-bf00-873175fde166	allowed-protocol-mapper-types	oidc-address-mapper
6a3e45f6-c4e6-4ec8-986e-da9af637baaf	31897337-0984-445a-aaf6-8fd0134a4e64	host-sending-registration-request-must-match	true
08f947d3-cc73-4ac0-86cb-1ddf7e27619c	31897337-0984-445a-aaf6-8fd0134a4e64	client-uris-must-match	true
\.


--
-- TOC entry 4169 (class 0 OID 17200)
-- Dependencies: 238
-- Data for Name: composite_role; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.composite_role (composite, child_role) FROM stdin;
98433947-9f4f-4b5e-ba52-054083394a41	cc8b0dba-4db5-4251-963d-c5853f01f1ce
98433947-9f4f-4b5e-ba52-054083394a41	f209b927-a5ca-49cd-8823-a9ddb0dafac0
98433947-9f4f-4b5e-ba52-054083394a41	4f709371-e7e3-42c9-9ea5-8950e6fc5caf
98433947-9f4f-4b5e-ba52-054083394a41	03b1d3c6-1e2f-42d7-875b-1819bd941dc3
98433947-9f4f-4b5e-ba52-054083394a41	96f8acc8-144b-433c-bade-93393af17820
98433947-9f4f-4b5e-ba52-054083394a41	c2815273-4de1-4b64-b146-87407884b9ed
98433947-9f4f-4b5e-ba52-054083394a41	cab8aeae-46e0-4b1f-9e37-faafad40fd6f
98433947-9f4f-4b5e-ba52-054083394a41	e3f071ac-806a-4826-9b95-31ad11a94373
98433947-9f4f-4b5e-ba52-054083394a41	eee4aee1-77af-4f08-a2ad-9df2ba9f7ff3
98433947-9f4f-4b5e-ba52-054083394a41	c3c2df40-cdc1-424c-97bb-8192e9e19974
98433947-9f4f-4b5e-ba52-054083394a41	4a76bcb8-81dc-4c0d-84e2-d9eeb737e85b
98433947-9f4f-4b5e-ba52-054083394a41	635f9a24-1bec-4414-a26b-89f760f055d6
98433947-9f4f-4b5e-ba52-054083394a41	6721760a-ebbb-4e5f-baa7-23ca556f6349
98433947-9f4f-4b5e-ba52-054083394a41	6fa33a70-6928-4c2b-b466-d8e30ad05cae
98433947-9f4f-4b5e-ba52-054083394a41	bf8704d5-6b3a-4758-a51b-764928cad4b7
98433947-9f4f-4b5e-ba52-054083394a41	17dfa8dd-46de-4b34-8bcb-0fc1c8e7bb7c
98433947-9f4f-4b5e-ba52-054083394a41	ea572503-4e00-4ed1-8cc3-e4af483aef23
98433947-9f4f-4b5e-ba52-054083394a41	75e508aa-baa2-45c7-9809-5d5766689b3b
03b1d3c6-1e2f-42d7-875b-1819bd941dc3	75e508aa-baa2-45c7-9809-5d5766689b3b
03b1d3c6-1e2f-42d7-875b-1819bd941dc3	bf8704d5-6b3a-4758-a51b-764928cad4b7
96f8acc8-144b-433c-bade-93393af17820	17dfa8dd-46de-4b34-8bcb-0fc1c8e7bb7c
9aaf53d1-0505-46c4-bd28-caf90f942e26	c49354d3-61b0-42b4-b5ac-bad58da03174
9aaf53d1-0505-46c4-bd28-caf90f942e26	817a2e98-5a0b-4022-a36e-71111fa9d7be
817a2e98-5a0b-4022-a36e-71111fa9d7be	f7b785d6-d5ce-4809-9e6d-6fc8e22f226f
a1c84256-ae2c-4597-b36b-52440c264bb6	13f2f225-989c-4675-9a11-6553b80dc736
98433947-9f4f-4b5e-ba52-054083394a41	4270b29f-80bf-476d-8bda-a80ef6e982ad
9aaf53d1-0505-46c4-bd28-caf90f942e26	4937246f-8c4b-49da-af40-69c64b20bf3f
9aaf53d1-0505-46c4-bd28-caf90f942e26	4da5261a-669c-4281-b2ec-b05e9292a4b5
98433947-9f4f-4b5e-ba52-054083394a41	68a2614e-7d2d-4d49-b3ab-1ddddfb7dab2
98433947-9f4f-4b5e-ba52-054083394a41	e70f9c29-e84a-4a64-bf9c-b1a6234cae2c
98433947-9f4f-4b5e-ba52-054083394a41	f7bac543-d8cc-4555-be77-9acd7b7fd908
98433947-9f4f-4b5e-ba52-054083394a41	04a8ea47-eb71-45e7-b39d-73771ff48beb
98433947-9f4f-4b5e-ba52-054083394a41	802a340a-f663-40f5-9f6a-36354b44c3a3
98433947-9f4f-4b5e-ba52-054083394a41	4a672d17-ce87-4178-baea-06bb46c3cec1
98433947-9f4f-4b5e-ba52-054083394a41	b30178a4-cf01-496a-86db-81b53152732e
98433947-9f4f-4b5e-ba52-054083394a41	835f30f7-b230-4ebc-8bc8-4f1bf0b4f11b
98433947-9f4f-4b5e-ba52-054083394a41	820b9a9b-2c71-4226-8158-31d1a7543a82
98433947-9f4f-4b5e-ba52-054083394a41	013fe034-df21-48b6-9c33-04973f5763c5
98433947-9f4f-4b5e-ba52-054083394a41	00249b89-5694-4c7b-85ef-2fc078fa61de
98433947-9f4f-4b5e-ba52-054083394a41	610de627-3313-4272-bb0c-49cfea89b250
98433947-9f4f-4b5e-ba52-054083394a41	3ce218e7-0701-45c1-9d23-3e77a576e1db
98433947-9f4f-4b5e-ba52-054083394a41	312a9626-04d5-4eed-af94-7e3d04e993f7
98433947-9f4f-4b5e-ba52-054083394a41	1776d96e-dcd4-437b-9ef2-3e74fe43c335
98433947-9f4f-4b5e-ba52-054083394a41	8192ff50-dbb1-44a5-90fd-124e7970aa93
98433947-9f4f-4b5e-ba52-054083394a41	d23a2b9f-92f8-457f-8563-87ddeb90a2b8
04a8ea47-eb71-45e7-b39d-73771ff48beb	1776d96e-dcd4-437b-9ef2-3e74fe43c335
f7bac543-d8cc-4555-be77-9acd7b7fd908	d23a2b9f-92f8-457f-8563-87ddeb90a2b8
f7bac543-d8cc-4555-be77-9acd7b7fd908	312a9626-04d5-4eed-af94-7e3d04e993f7
5a19c142-dcdc-4dce-99d0-dc1003430f70	14f02357-36a4-4afe-a524-8c567db39451
5a19c142-dcdc-4dce-99d0-dc1003430f70	156a14fb-261c-4bd6-95a5-7584fa85fafd
5a19c142-dcdc-4dce-99d0-dc1003430f70	bdd9af62-7c45-47fe-9d9d-a11af9ab5583
5a19c142-dcdc-4dce-99d0-dc1003430f70	9e371d9c-ffea-4b79-83d2-1c20b872a1d5
5a19c142-dcdc-4dce-99d0-dc1003430f70	65420526-8bb6-4a21-a900-ed7e14f4cfaf
5a19c142-dcdc-4dce-99d0-dc1003430f70	5986b6f8-6876-4c03-8af2-942ea7402e4e
5a19c142-dcdc-4dce-99d0-dc1003430f70	89fbef37-0e96-49b8-9939-dd1a57a5163b
5a19c142-dcdc-4dce-99d0-dc1003430f70	0940ba28-50bf-42d5-95b7-20792af46f82
5a19c142-dcdc-4dce-99d0-dc1003430f70	4230889f-cffc-4490-984a-9d730bccde98
5a19c142-dcdc-4dce-99d0-dc1003430f70	5b58ae8f-48ba-453c-99f4-bf5229430c65
5a19c142-dcdc-4dce-99d0-dc1003430f70	065622fb-0985-4c74-9916-46b3c1218e41
5a19c142-dcdc-4dce-99d0-dc1003430f70	e328bce9-2bab-43ee-b232-2cf206428589
5a19c142-dcdc-4dce-99d0-dc1003430f70	3e02b97e-052b-48f8-b9b7-9ceedd39094a
5a19c142-dcdc-4dce-99d0-dc1003430f70	a49b8441-d99a-4cdc-9a22-af382d9d0ac1
5a19c142-dcdc-4dce-99d0-dc1003430f70	782c4764-8359-4c1c-9ace-26e0155067e2
5a19c142-dcdc-4dce-99d0-dc1003430f70	15e28fea-a513-42eb-9f90-d97892f6a661
5a19c142-dcdc-4dce-99d0-dc1003430f70	42bb4424-9d6c-425f-ab0c-088d05b990f0
9e371d9c-ffea-4b79-83d2-1c20b872a1d5	782c4764-8359-4c1c-9ace-26e0155067e2
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	a49b8441-d99a-4cdc-9a22-af382d9d0ac1
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	42bb4424-9d6c-425f-ab0c-088d05b990f0
d8c5e45d-a096-4e15-928d-c1ac4f013147	df16a083-8e39-4a25-b360-f185234422ca
d8c5e45d-a096-4e15-928d-c1ac4f013147	b23b58a3-b84c-4817-95ee-c9e253c29baf
b23b58a3-b84c-4817-95ee-c9e253c29baf	94193953-57fd-42da-a9eb-74f28354f93a
778f87d7-602b-4db7-a2e8-94115d3bea42	727e6380-eec2-4065-8995-5c1309cf0cac
98433947-9f4f-4b5e-ba52-054083394a41	d1801470-35b2-4f12-8059-c29ee422107a
5a19c142-dcdc-4dce-99d0-dc1003430f70	67232ca4-983a-4b47-af6c-575f6142975c
d8c5e45d-a096-4e15-928d-c1ac4f013147	592ece23-9866-4e4b-9c75-b8443176c72a
d8c5e45d-a096-4e15-928d-c1ac4f013147	f66d08c6-bf87-47ea-8d8d-a2d69a375aa3
\.


--
-- TOC entry 4170 (class 0 OID 17203)
-- Dependencies: 239
-- Data for Name: credential; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.credential (id, salt, type, user_id, created_date, user_label, secret_data, credential_data, priority) FROM stdin;
c1157110-592b-4b07-80d2-b38e6df092ad	\N	password	7cd564f4-89e9-4769-a14f-3f52fc12ff48	1699444751598	\N	{"value":"9SGdEc1Ke4rNkNPWRDJtirfHK0klmBf4IGmoxku7viE=","salt":"MzSAhMPUdNtqrSoKPHeVPQ==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
5d0f3097-58f7-4725-84ab-1611e352cbe6	\N	password	da528d3e-795b-4df0-9693-b7e58f47bc8e	1700198347785	\N	{"value":"oyY69wLpRm6WRs2d7w60vVU1bjFNOsn9y2paw2jiya8=","salt":"2p6XEP79nV6E2vtPyHbN2A==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
ddc8b3cd-550b-44ae-a766-6f565880b384	\N	password	1ee0d8c5-42a2-49b1-acbf-24bfdc6c17b9	1700198478443	\N	{"value":"/2m6y775pZ3uwlaIrhgXABziGTfLf2ucBq1NClXIWOY=","salt":"P5p3QjrfkrlB1hHAEcKV3A==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
d7362941-5ef6-41b4-a3fb-00b2df211c25	\N	password	4d4b43f1-5cbb-4a17-b78c-cd97a36bb300	1700198485691	\N	{"value":"mJ7UGXpDcryY+bAg9nwXAo0zgFR26IYolMjfvCn+gXk=","salt":"FAmfwy1YsNEovrid3+dFNQ==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
892a3d8a-f038-4c81-87c3-5154e725a0f4	\N	password	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	1735813150651	My password	{"value":"IKnv4AICzdoQA4QXs3hJJ8PIUIb3HbiHNzPNA39K92E=","salt":"87VuXrb2qsnvLMQKfRJl0A==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
00a989b8-6dbd-4bbf-8c9e-20804ada4521	\N	password	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	1738573218511	My password	{"value":"sJlnJqUNvyeQWlbey8Yd3R6oRf3R9i1BzLLEd6dyFOE=","salt":"hIJI1Nypyvg/NigbFHuhnw==","additionalParameters":{}}	{"hashIterations":27500,"algorithm":"pbkdf2-sha256","additionalParameters":{}}	10
\.


--
-- TOC entry 4171 (class 0 OID 17208)
-- Dependencies: 240
-- Data for Name: databasechangelog; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.databasechangelog (id, author, filename, dateexecuted, orderexecuted, exectype, md5sum, description, comments, tag, liquibase, contexts, labels, deployment_id) FROM stdin;
1.0.0.Final-KEYCLOAK-5461	sthorger@redhat.com	META-INF/jpa-changelog-1.0.0.Final.xml	2023-11-08 11:59:08.198227	1	EXECUTED	8:bda77d94bf90182a1e30c24f1c155ec7	createTable tableName=APPLICATION_DEFAULT_ROLES; createTable tableName=CLIENT; createTable tableName=CLIENT_SESSION; createTable tableName=CLIENT_SESSION_ROLE; createTable tableName=COMPOSITE_ROLE; createTable tableName=CREDENTIAL; createTable tab...		\N	4.16.1	\N	\N	9444747658
1.0.0.Final-KEYCLOAK-5461	sthorger@redhat.com	META-INF/db2-jpa-changelog-1.0.0.Final.xml	2023-11-08 11:59:08.206579	2	MARK_RAN	8:1ecb330f30986693d1cba9ab579fa219	createTable tableName=APPLICATION_DEFAULT_ROLES; createTable tableName=CLIENT; createTable tableName=CLIENT_SESSION; createTable tableName=CLIENT_SESSION_ROLE; createTable tableName=COMPOSITE_ROLE; createTable tableName=CREDENTIAL; createTable tab...		\N	4.16.1	\N	\N	9444747658
1.1.0.Beta1	sthorger@redhat.com	META-INF/jpa-changelog-1.1.0.Beta1.xml	2023-11-08 11:59:08.249964	3	EXECUTED	8:cb7ace19bc6d959f305605d255d4c843	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION; createTable tableName=CLIENT_ATTRIBUTES; createTable tableName=CLIENT_SESSION_NOTE; createTable tableName=APP_NODE_REGISTRATIONS; addColumn table...		\N	4.16.1	\N	\N	9444747658
1.1.0.Final	sthorger@redhat.com	META-INF/jpa-changelog-1.1.0.Final.xml	2023-11-08 11:59:08.254594	4	EXECUTED	8:80230013e961310e6872e871be424a63	renameColumn newColumnName=EVENT_TIME, oldColumnName=TIME, tableName=EVENT_ENTITY		\N	4.16.1	\N	\N	9444747658
1.2.0.Beta1	psilva@redhat.com	META-INF/jpa-changelog-1.2.0.Beta1.xml	2023-11-08 11:59:08.351929	5	EXECUTED	8:67f4c20929126adc0c8e9bf48279d244	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION; createTable tableName=PROTOCOL_MAPPER; createTable tableName=PROTOCOL_MAPPER_CONFIG; createTable tableName=...		\N	4.16.1	\N	\N	9444747658
1.2.0.Beta1	psilva@redhat.com	META-INF/db2-jpa-changelog-1.2.0.Beta1.xml	2023-11-08 11:59:08.358827	6	MARK_RAN	8:7311018b0b8179ce14628ab412bb6783	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION; createTable tableName=PROTOCOL_MAPPER; createTable tableName=PROTOCOL_MAPPER_CONFIG; createTable tableName=...		\N	4.16.1	\N	\N	9444747658
1.2.0.RC1	bburke@redhat.com	META-INF/jpa-changelog-1.2.0.CR1.xml	2023-11-08 11:59:08.468928	7	EXECUTED	8:037ba1216c3640f8785ee6b8e7c8e3c1	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete tableName=USER_SESSION; createTable tableName=MIGRATION_MODEL; createTable tableName=IDENTITY_P...		\N	4.16.1	\N	\N	9444747658
1.2.0.RC1	bburke@redhat.com	META-INF/db2-jpa-changelog-1.2.0.CR1.xml	2023-11-08 11:59:08.471278	8	MARK_RAN	8:7fe6ffe4af4df289b3157de32c624263	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete tableName=USER_SESSION; createTable tableName=MIGRATION_MODEL; createTable tableName=IDENTITY_P...		\N	4.16.1	\N	\N	9444747658
1.2.0.Final	keycloak	META-INF/jpa-changelog-1.2.0.Final.xml	2023-11-08 11:59:08.478123	9	EXECUTED	8:9c136bc3187083a98745c7d03bc8a303	update tableName=CLIENT; update tableName=CLIENT; update tableName=CLIENT		\N	4.16.1	\N	\N	9444747658
1.3.0	bburke@redhat.com	META-INF/jpa-changelog-1.3.0.xml	2023-11-08 11:59:08.564381	10	EXECUTED	8:b5f09474dca81fb56a97cf5b6553d331	delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_PROT_MAPPER; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete tableName=USER_SESSION; createTable tableName=ADMI...		\N	4.16.1	\N	\N	9444747658
1.4.0	bburke@redhat.com	META-INF/jpa-changelog-1.4.0.xml	2023-11-08 11:59:08.620394	11	EXECUTED	8:ca924f31bd2a3b219fdcfe78c82dacf4	delete tableName=CLIENT_SESSION_AUTH_STATUS; delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_PROT_MAPPER; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete table...		\N	4.16.1	\N	\N	9444747658
1.4.0	bburke@redhat.com	META-INF/db2-jpa-changelog-1.4.0.xml	2023-11-08 11:59:08.622397	12	MARK_RAN	8:8acad7483e106416bcfa6f3b824a16cd	delete tableName=CLIENT_SESSION_AUTH_STATUS; delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_PROT_MAPPER; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete table...		\N	4.16.1	\N	\N	9444747658
1.5.0	bburke@redhat.com	META-INF/jpa-changelog-1.5.0.xml	2023-11-08 11:59:08.661802	13	EXECUTED	8:9b1266d17f4f87c78226f5055408fd5e	delete tableName=CLIENT_SESSION_AUTH_STATUS; delete tableName=CLIENT_SESSION_ROLE; delete tableName=CLIENT_SESSION_PROT_MAPPER; delete tableName=CLIENT_SESSION_NOTE; delete tableName=CLIENT_SESSION; delete tableName=USER_SESSION_NOTE; delete table...		\N	4.16.1	\N	\N	9444747658
1.6.1_from15	mposolda@redhat.com	META-INF/jpa-changelog-1.6.1.xml	2023-11-08 11:59:08.682144	14	EXECUTED	8:d80ec4ab6dbfe573550ff72396c7e910	addColumn tableName=REALM; addColumn tableName=KEYCLOAK_ROLE; addColumn tableName=CLIENT; createTable tableName=OFFLINE_USER_SESSION; createTable tableName=OFFLINE_CLIENT_SESSION; addPrimaryKey constraintName=CONSTRAINT_OFFL_US_SES_PK2, tableName=...		\N	4.16.1	\N	\N	9444747658
1.6.1_from16-pre	mposolda@redhat.com	META-INF/jpa-changelog-1.6.1.xml	2023-11-08 11:59:08.683812	15	MARK_RAN	8:d86eb172171e7c20b9c849b584d147b2	delete tableName=OFFLINE_CLIENT_SESSION; delete tableName=OFFLINE_USER_SESSION		\N	4.16.1	\N	\N	9444747658
1.6.1_from16	mposolda@redhat.com	META-INF/jpa-changelog-1.6.1.xml	2023-11-08 11:59:08.686242	16	MARK_RAN	8:5735f46f0fa60689deb0ecdc2a0dea22	dropPrimaryKey constraintName=CONSTRAINT_OFFLINE_US_SES_PK, tableName=OFFLINE_USER_SESSION; dropPrimaryKey constraintName=CONSTRAINT_OFFLINE_CL_SES_PK, tableName=OFFLINE_CLIENT_SESSION; addColumn tableName=OFFLINE_USER_SESSION; update tableName=OF...		\N	4.16.1	\N	\N	9444747658
1.6.1	mposolda@redhat.com	META-INF/jpa-changelog-1.6.1.xml	2023-11-08 11:59:08.695903	17	EXECUTED	8:d41d8cd98f00b204e9800998ecf8427e	empty		\N	4.16.1	\N	\N	9444747658
1.7.0	bburke@redhat.com	META-INF/jpa-changelog-1.7.0.xml	2023-11-08 11:59:08.766547	18	EXECUTED	8:5c1a8fd2014ac7fc43b90a700f117b23	createTable tableName=KEYCLOAK_GROUP; createTable tableName=GROUP_ROLE_MAPPING; createTable tableName=GROUP_ATTRIBUTE; createTable tableName=USER_GROUP_MEMBERSHIP; createTable tableName=REALM_DEFAULT_GROUPS; addColumn tableName=IDENTITY_PROVIDER; ...		\N	4.16.1	\N	\N	9444747658
1.8.0	mposolda@redhat.com	META-INF/jpa-changelog-1.8.0.xml	2023-11-08 11:59:08.823147	19	EXECUTED	8:1f6c2c2dfc362aff4ed75b3f0ef6b331	addColumn tableName=IDENTITY_PROVIDER; createTable tableName=CLIENT_TEMPLATE; createTable tableName=CLIENT_TEMPLATE_ATTRIBUTES; createTable tableName=TEMPLATE_SCOPE_MAPPING; dropNotNullConstraint columnName=CLIENT_ID, tableName=PROTOCOL_MAPPER; ad...		\N	4.16.1	\N	\N	9444747658
1.8.0-2	keycloak	META-INF/jpa-changelog-1.8.0.xml	2023-11-08 11:59:08.827679	20	EXECUTED	8:dee9246280915712591f83a127665107	dropDefaultValue columnName=ALGORITHM, tableName=CREDENTIAL; update tableName=CREDENTIAL		\N	4.16.1	\N	\N	9444747658
1.8.0	mposolda@redhat.com	META-INF/db2-jpa-changelog-1.8.0.xml	2023-11-08 11:59:08.829092	21	MARK_RAN	8:9eb2ee1fa8ad1c5e426421a6f8fdfa6a	addColumn tableName=IDENTITY_PROVIDER; createTable tableName=CLIENT_TEMPLATE; createTable tableName=CLIENT_TEMPLATE_ATTRIBUTES; createTable tableName=TEMPLATE_SCOPE_MAPPING; dropNotNullConstraint columnName=CLIENT_ID, tableName=PROTOCOL_MAPPER; ad...		\N	4.16.1	\N	\N	9444747658
1.8.0-2	keycloak	META-INF/db2-jpa-changelog-1.8.0.xml	2023-11-08 11:59:08.831973	22	MARK_RAN	8:dee9246280915712591f83a127665107	dropDefaultValue columnName=ALGORITHM, tableName=CREDENTIAL; update tableName=CREDENTIAL		\N	4.16.1	\N	\N	9444747658
1.9.0	mposolda@redhat.com	META-INF/jpa-changelog-1.9.0.xml	2023-11-08 11:59:08.852385	23	EXECUTED	8:d9fa18ffa355320395b86270680dd4fe	update tableName=REALM; update tableName=REALM; update tableName=REALM; update tableName=REALM; update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=REALM; update tableName=REALM; customChange; dr...		\N	4.16.1	\N	\N	9444747658
1.9.1	keycloak	META-INF/jpa-changelog-1.9.1.xml	2023-11-08 11:59:08.856824	24	EXECUTED	8:90cff506fedb06141ffc1c71c4a1214c	modifyDataType columnName=PRIVATE_KEY, tableName=REALM; modifyDataType columnName=PUBLIC_KEY, tableName=REALM; modifyDataType columnName=CERTIFICATE, tableName=REALM		\N	4.16.1	\N	\N	9444747658
1.9.1	keycloak	META-INF/db2-jpa-changelog-1.9.1.xml	2023-11-08 11:59:08.858113	25	MARK_RAN	8:11a788aed4961d6d29c427c063af828c	modifyDataType columnName=PRIVATE_KEY, tableName=REALM; modifyDataType columnName=CERTIFICATE, tableName=REALM		\N	4.16.1	\N	\N	9444747658
1.9.2	keycloak	META-INF/jpa-changelog-1.9.2.xml	2023-11-08 11:59:08.880564	26	EXECUTED	8:a4218e51e1faf380518cce2af5d39b43	createIndex indexName=IDX_USER_EMAIL, tableName=USER_ENTITY; createIndex indexName=IDX_USER_ROLE_MAPPING, tableName=USER_ROLE_MAPPING; createIndex indexName=IDX_USER_GROUP_MAPPING, tableName=USER_GROUP_MEMBERSHIP; createIndex indexName=IDX_USER_CO...		\N	4.16.1	\N	\N	9444747658
authz-2.0.0	psilva@redhat.com	META-INF/jpa-changelog-authz-2.0.0.xml	2023-11-08 11:59:08.943312	27	EXECUTED	8:d9e9a1bfaa644da9952456050f07bbdc	createTable tableName=RESOURCE_SERVER; addPrimaryKey constraintName=CONSTRAINT_FARS, tableName=RESOURCE_SERVER; addUniqueConstraint constraintName=UK_AU8TT6T700S9V50BU18WS5HA6, tableName=RESOURCE_SERVER; createTable tableName=RESOURCE_SERVER_RESOU...		\N	4.16.1	\N	\N	9444747658
authz-2.5.1	psilva@redhat.com	META-INF/jpa-changelog-authz-2.5.1.xml	2023-11-08 11:59:08.950482	28	EXECUTED	8:d1bf991a6163c0acbfe664b615314505	update tableName=RESOURCE_SERVER_POLICY		\N	4.16.1	\N	\N	9444747658
2.1.0-KEYCLOAK-5461	bburke@redhat.com	META-INF/jpa-changelog-2.1.0.xml	2023-11-08 11:59:09.001655	29	EXECUTED	8:88a743a1e87ec5e30bf603da68058a8c	createTable tableName=BROKER_LINK; createTable tableName=FED_USER_ATTRIBUTE; createTable tableName=FED_USER_CONSENT; createTable tableName=FED_USER_CONSENT_ROLE; createTable tableName=FED_USER_CONSENT_PROT_MAPPER; createTable tableName=FED_USER_CR...		\N	4.16.1	\N	\N	9444747658
2.2.0	bburke@redhat.com	META-INF/jpa-changelog-2.2.0.xml	2023-11-08 11:59:09.012128	30	EXECUTED	8:c5517863c875d325dea463d00ec26d7a	addColumn tableName=ADMIN_EVENT_ENTITY; createTable tableName=CREDENTIAL_ATTRIBUTE; createTable tableName=FED_CREDENTIAL_ATTRIBUTE; modifyDataType columnName=VALUE, tableName=CREDENTIAL; addForeignKeyConstraint baseTableName=FED_CREDENTIAL_ATTRIBU...		\N	4.16.1	\N	\N	9444747658
2.3.0	bburke@redhat.com	META-INF/jpa-changelog-2.3.0.xml	2023-11-08 11:59:09.027209	31	EXECUTED	8:ada8b4833b74a498f376d7136bc7d327	createTable tableName=FEDERATED_USER; addPrimaryKey constraintName=CONSTR_FEDERATED_USER, tableName=FEDERATED_USER; dropDefaultValue columnName=TOTP, tableName=USER_ENTITY; dropColumn columnName=TOTP, tableName=USER_ENTITY; addColumn tableName=IDE...		\N	4.16.1	\N	\N	9444747658
2.4.0	bburke@redhat.com	META-INF/jpa-changelog-2.4.0.xml	2023-11-08 11:59:09.03281	32	EXECUTED	8:b9b73c8ea7299457f99fcbb825c263ba	customChange		\N	4.16.1	\N	\N	9444747658
2.5.0	bburke@redhat.com	META-INF/jpa-changelog-2.5.0.xml	2023-11-08 11:59:09.038735	33	EXECUTED	8:07724333e625ccfcfc5adc63d57314f3	customChange; modifyDataType columnName=USER_ID, tableName=OFFLINE_USER_SESSION		\N	4.16.1	\N	\N	9444747658
2.5.0-unicode-oracle	hmlnarik@redhat.com	META-INF/jpa-changelog-2.5.0.xml	2023-11-08 11:59:09.039966	34	MARK_RAN	8:8b6fd445958882efe55deb26fc541a7b	modifyDataType columnName=DESCRIPTION, tableName=AUTHENTICATION_FLOW; modifyDataType columnName=DESCRIPTION, tableName=CLIENT_TEMPLATE; modifyDataType columnName=DESCRIPTION, tableName=RESOURCE_SERVER_POLICY; modifyDataType columnName=DESCRIPTION,...		\N	4.16.1	\N	\N	9444747658
2.5.0-unicode-other-dbs	hmlnarik@redhat.com	META-INF/jpa-changelog-2.5.0.xml	2023-11-08 11:59:09.061452	35	EXECUTED	8:29b29cfebfd12600897680147277a9d7	modifyDataType columnName=DESCRIPTION, tableName=AUTHENTICATION_FLOW; modifyDataType columnName=DESCRIPTION, tableName=CLIENT_TEMPLATE; modifyDataType columnName=DESCRIPTION, tableName=RESOURCE_SERVER_POLICY; modifyDataType columnName=DESCRIPTION,...		\N	4.16.1	\N	\N	9444747658
2.5.0-duplicate-email-support	slawomir@dabek.name	META-INF/jpa-changelog-2.5.0.xml	2023-11-08 11:59:09.065593	36	EXECUTED	8:73ad77ca8fd0410c7f9f15a471fa52bc	addColumn tableName=REALM		\N	4.16.1	\N	\N	9444747658
2.5.0-unique-group-names	hmlnarik@redhat.com	META-INF/jpa-changelog-2.5.0.xml	2023-11-08 11:59:09.070023	37	EXECUTED	8:64f27a6fdcad57f6f9153210f2ec1bdb	addUniqueConstraint constraintName=SIBLING_NAMES, tableName=KEYCLOAK_GROUP		\N	4.16.1	\N	\N	9444747658
2.5.1	bburke@redhat.com	META-INF/jpa-changelog-2.5.1.xml	2023-11-08 11:59:09.073182	38	EXECUTED	8:27180251182e6c31846c2ddab4bc5781	addColumn tableName=FED_USER_CONSENT		\N	4.16.1	\N	\N	9444747658
3.0.0	bburke@redhat.com	META-INF/jpa-changelog-3.0.0.xml	2023-11-08 11:59:09.076192	39	EXECUTED	8:d56f201bfcfa7a1413eb3e9bc02978f9	addColumn tableName=IDENTITY_PROVIDER		\N	4.16.1	\N	\N	9444747658
3.2.0-fix	keycloak	META-INF/jpa-changelog-3.2.0.xml	2023-11-08 11:59:09.077345	40	MARK_RAN	8:91f5522bf6afdc2077dfab57fbd3455c	addNotNullConstraint columnName=REALM_ID, tableName=CLIENT_INITIAL_ACCESS		\N	4.16.1	\N	\N	9444747658
3.2.0-fix-with-keycloak-5416	keycloak	META-INF/jpa-changelog-3.2.0.xml	2023-11-08 11:59:09.079147	41	MARK_RAN	8:0f01b554f256c22caeb7d8aee3a1cdc8	dropIndex indexName=IDX_CLIENT_INIT_ACC_REALM, tableName=CLIENT_INITIAL_ACCESS; addNotNullConstraint columnName=REALM_ID, tableName=CLIENT_INITIAL_ACCESS; createIndex indexName=IDX_CLIENT_INIT_ACC_REALM, tableName=CLIENT_INITIAL_ACCESS		\N	4.16.1	\N	\N	9444747658
3.2.0-fix-offline-sessions	hmlnarik	META-INF/jpa-changelog-3.2.0.xml	2023-11-08 11:59:09.085504	42	EXECUTED	8:ab91cf9cee415867ade0e2df9651a947	customChange		\N	4.16.1	\N	\N	9444747658
3.2.0-fixed	keycloak	META-INF/jpa-changelog-3.2.0.xml	2023-11-08 11:59:09.171755	43	EXECUTED	8:ceac9b1889e97d602caf373eadb0d4b7	addColumn tableName=REALM; dropPrimaryKey constraintName=CONSTRAINT_OFFL_CL_SES_PK2, tableName=OFFLINE_CLIENT_SESSION; dropColumn columnName=CLIENT_SESSION_ID, tableName=OFFLINE_CLIENT_SESSION; addPrimaryKey constraintName=CONSTRAINT_OFFL_CL_SES_P...		\N	4.16.1	\N	\N	9444747658
3.3.0	keycloak	META-INF/jpa-changelog-3.3.0.xml	2023-11-08 11:59:09.17504	44	EXECUTED	8:84b986e628fe8f7fd8fd3c275c5259f2	addColumn tableName=USER_ENTITY		\N	4.16.1	\N	\N	9444747658
authz-3.4.0.CR1-resource-server-pk-change-part1	glavoie@gmail.com	META-INF/jpa-changelog-authz-3.4.0.CR1.xml	2023-11-08 11:59:09.178343	45	EXECUTED	8:a164ae073c56ffdbc98a615493609a52	addColumn tableName=RESOURCE_SERVER_POLICY; addColumn tableName=RESOURCE_SERVER_RESOURCE; addColumn tableName=RESOURCE_SERVER_SCOPE		\N	4.16.1	\N	\N	9444747658
authz-3.4.0.CR1-resource-server-pk-change-part2-KEYCLOAK-6095	hmlnarik@redhat.com	META-INF/jpa-changelog-authz-3.4.0.CR1.xml	2023-11-08 11:59:09.183051	46	EXECUTED	8:70a2b4f1f4bd4dbf487114bdb1810e64	customChange		\N	4.16.1	\N	\N	9444747658
authz-3.4.0.CR1-resource-server-pk-change-part3-fixed	glavoie@gmail.com	META-INF/jpa-changelog-authz-3.4.0.CR1.xml	2023-11-08 11:59:09.184005	47	MARK_RAN	8:7be68b71d2f5b94b8df2e824f2860fa2	dropIndex indexName=IDX_RES_SERV_POL_RES_SERV, tableName=RESOURCE_SERVER_POLICY; dropIndex indexName=IDX_RES_SRV_RES_RES_SRV, tableName=RESOURCE_SERVER_RESOURCE; dropIndex indexName=IDX_RES_SRV_SCOPE_RES_SRV, tableName=RESOURCE_SERVER_SCOPE		\N	4.16.1	\N	\N	9444747658
authz-3.4.0.CR1-resource-server-pk-change-part3-fixed-nodropindex	glavoie@gmail.com	META-INF/jpa-changelog-authz-3.4.0.CR1.xml	2023-11-08 11:59:09.211696	48	EXECUTED	8:bab7c631093c3861d6cf6144cd944982	addNotNullConstraint columnName=RESOURCE_SERVER_CLIENT_ID, tableName=RESOURCE_SERVER_POLICY; addNotNullConstraint columnName=RESOURCE_SERVER_CLIENT_ID, tableName=RESOURCE_SERVER_RESOURCE; addNotNullConstraint columnName=RESOURCE_SERVER_CLIENT_ID, ...		\N	4.16.1	\N	\N	9444747658
authn-3.4.0.CR1-refresh-token-max-reuse	glavoie@gmail.com	META-INF/jpa-changelog-authz-3.4.0.CR1.xml	2023-11-08 11:59:09.2152	49	EXECUTED	8:fa809ac11877d74d76fe40869916daad	addColumn tableName=REALM		\N	4.16.1	\N	\N	9444747658
3.4.0	keycloak	META-INF/jpa-changelog-3.4.0.xml	2023-11-08 11:59:09.246186	50	EXECUTED	8:fac23540a40208f5f5e326f6ceb4d291	addPrimaryKey constraintName=CONSTRAINT_REALM_DEFAULT_ROLES, tableName=REALM_DEFAULT_ROLES; addPrimaryKey constraintName=CONSTRAINT_COMPOSITE_ROLE, tableName=COMPOSITE_ROLE; addPrimaryKey constraintName=CONSTR_REALM_DEFAULT_GROUPS, tableName=REALM...		\N	4.16.1	\N	\N	9444747658
3.4.0-KEYCLOAK-5230	hmlnarik@redhat.com	META-INF/jpa-changelog-3.4.0.xml	2023-11-08 11:59:09.267565	51	EXECUTED	8:2612d1b8a97e2b5588c346e817307593	createIndex indexName=IDX_FU_ATTRIBUTE, tableName=FED_USER_ATTRIBUTE; createIndex indexName=IDX_FU_CONSENT, tableName=FED_USER_CONSENT; createIndex indexName=IDX_FU_CONSENT_RU, tableName=FED_USER_CONSENT; createIndex indexName=IDX_FU_CREDENTIAL, t...		\N	4.16.1	\N	\N	9444747658
3.4.1	psilva@redhat.com	META-INF/jpa-changelog-3.4.1.xml	2023-11-08 11:59:09.270704	52	EXECUTED	8:9842f155c5db2206c88bcb5d1046e941	modifyDataType columnName=VALUE, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
3.4.2	keycloak	META-INF/jpa-changelog-3.4.2.xml	2023-11-08 11:59:09.273902	53	EXECUTED	8:2e12e06e45498406db72d5b3da5bbc76	update tableName=REALM		\N	4.16.1	\N	\N	9444747658
3.4.2-KEYCLOAK-5172	mkanis@redhat.com	META-INF/jpa-changelog-3.4.2.xml	2023-11-08 11:59:09.276879	54	EXECUTED	8:33560e7c7989250c40da3abdabdc75a4	update tableName=CLIENT		\N	4.16.1	\N	\N	9444747658
4.0.0-KEYCLOAK-6335	bburke@redhat.com	META-INF/jpa-changelog-4.0.0.xml	2023-11-08 11:59:09.28335	55	EXECUTED	8:87a8d8542046817a9107c7eb9cbad1cd	createTable tableName=CLIENT_AUTH_FLOW_BINDINGS; addPrimaryKey constraintName=C_CLI_FLOW_BIND, tableName=CLIENT_AUTH_FLOW_BINDINGS		\N	4.16.1	\N	\N	9444747658
4.0.0-CLEANUP-UNUSED-TABLE	bburke@redhat.com	META-INF/jpa-changelog-4.0.0.xml	2023-11-08 11:59:09.289154	56	EXECUTED	8:3ea08490a70215ed0088c273d776311e	dropTable tableName=CLIENT_IDENTITY_PROV_MAPPING		\N	4.16.1	\N	\N	9444747658
4.0.0-KEYCLOAK-6228	bburke@redhat.com	META-INF/jpa-changelog-4.0.0.xml	2023-11-08 11:59:09.305751	57	EXECUTED	8:2d56697c8723d4592ab608ce14b6ed68	dropUniqueConstraint constraintName=UK_JKUWUVD56ONTGSUHOGM8UEWRT, tableName=USER_CONSENT; dropNotNullConstraint columnName=CLIENT_ID, tableName=USER_CONSENT; addColumn tableName=USER_CONSENT; addUniqueConstraint constraintName=UK_JKUWUVD56ONTGSUHO...		\N	4.16.1	\N	\N	9444747658
4.0.0-KEYCLOAK-5579-fixed	mposolda@redhat.com	META-INF/jpa-changelog-4.0.0.xml	2023-11-08 11:59:09.379167	58	EXECUTED	8:3e423e249f6068ea2bbe48bf907f9d86	dropForeignKeyConstraint baseTableName=CLIENT_TEMPLATE_ATTRIBUTES, constraintName=FK_CL_TEMPL_ATTR_TEMPL; renameTable newTableName=CLIENT_SCOPE_ATTRIBUTES, oldTableName=CLIENT_TEMPLATE_ATTRIBUTES; renameColumn newColumnName=SCOPE_ID, oldColumnName...		\N	4.16.1	\N	\N	9444747658
authz-4.0.0.CR1	psilva@redhat.com	META-INF/jpa-changelog-authz-4.0.0.CR1.xml	2023-11-08 11:59:09.401258	59	EXECUTED	8:15cabee5e5df0ff099510a0fc03e4103	createTable tableName=RESOURCE_SERVER_PERM_TICKET; addPrimaryKey constraintName=CONSTRAINT_FAPMT, tableName=RESOURCE_SERVER_PERM_TICKET; addForeignKeyConstraint baseTableName=RESOURCE_SERVER_PERM_TICKET, constraintName=FK_FRSRHO213XCX4WNKOG82SSPMT...		\N	4.16.1	\N	\N	9444747658
authz-4.0.0.Beta3	psilva@redhat.com	META-INF/jpa-changelog-authz-4.0.0.Beta3.xml	2023-11-08 11:59:09.405912	60	EXECUTED	8:4b80200af916ac54d2ffbfc47918ab0e	addColumn tableName=RESOURCE_SERVER_POLICY; addColumn tableName=RESOURCE_SERVER_PERM_TICKET; addForeignKeyConstraint baseTableName=RESOURCE_SERVER_PERM_TICKET, constraintName=FK_FRSRPO2128CX4WNKOG82SSRFY, referencedTableName=RESOURCE_SERVER_POLICY		\N	4.16.1	\N	\N	9444747658
authz-4.2.0.Final	mhajas@redhat.com	META-INF/jpa-changelog-authz-4.2.0.Final.xml	2023-11-08 11:59:09.413111	61	EXECUTED	8:66564cd5e168045d52252c5027485bbb	createTable tableName=RESOURCE_URIS; addForeignKeyConstraint baseTableName=RESOURCE_URIS, constraintName=FK_RESOURCE_SERVER_URIS, referencedTableName=RESOURCE_SERVER_RESOURCE; customChange; dropColumn columnName=URI, tableName=RESOURCE_SERVER_RESO...		\N	4.16.1	\N	\N	9444747658
authz-4.2.0.Final-KEYCLOAK-9944	hmlnarik@redhat.com	META-INF/jpa-changelog-authz-4.2.0.Final.xml	2023-11-08 11:59:09.4179	62	EXECUTED	8:1c7064fafb030222be2bd16ccf690f6f	addPrimaryKey constraintName=CONSTRAINT_RESOUR_URIS_PK, tableName=RESOURCE_URIS		\N	4.16.1	\N	\N	9444747658
4.2.0-KEYCLOAK-6313	wadahiro@gmail.com	META-INF/jpa-changelog-4.2.0.xml	2023-11-08 11:59:09.420578	63	EXECUTED	8:2de18a0dce10cdda5c7e65c9b719b6e5	addColumn tableName=REQUIRED_ACTION_PROVIDER		\N	4.16.1	\N	\N	9444747658
4.3.0-KEYCLOAK-7984	wadahiro@gmail.com	META-INF/jpa-changelog-4.3.0.xml	2023-11-08 11:59:09.422823	64	EXECUTED	8:03e413dd182dcbd5c57e41c34d0ef682	update tableName=REQUIRED_ACTION_PROVIDER		\N	4.16.1	\N	\N	9444747658
4.6.0-KEYCLOAK-7950	psilva@redhat.com	META-INF/jpa-changelog-4.6.0.xml	2023-11-08 11:59:09.425304	65	EXECUTED	8:d27b42bb2571c18fbe3fe4e4fb7582a7	update tableName=RESOURCE_SERVER_RESOURCE		\N	4.16.1	\N	\N	9444747658
4.6.0-KEYCLOAK-8377	keycloak	META-INF/jpa-changelog-4.6.0.xml	2023-11-08 11:59:09.434447	66	EXECUTED	8:698baf84d9fd0027e9192717c2154fb8	createTable tableName=ROLE_ATTRIBUTE; addPrimaryKey constraintName=CONSTRAINT_ROLE_ATTRIBUTE_PK, tableName=ROLE_ATTRIBUTE; addForeignKeyConstraint baseTableName=ROLE_ATTRIBUTE, constraintName=FK_ROLE_ATTRIBUTE_ID, referencedTableName=KEYCLOAK_ROLE...		\N	4.16.1	\N	\N	9444747658
4.6.0-KEYCLOAK-8555	gideonray@gmail.com	META-INF/jpa-changelog-4.6.0.xml	2023-11-08 11:59:09.438224	67	EXECUTED	8:ced8822edf0f75ef26eb51582f9a821a	createIndex indexName=IDX_COMPONENT_PROVIDER_TYPE, tableName=COMPONENT		\N	4.16.1	\N	\N	9444747658
4.7.0-KEYCLOAK-1267	sguilhen@redhat.com	META-INF/jpa-changelog-4.7.0.xml	2023-11-08 11:59:09.44145	68	EXECUTED	8:f0abba004cf429e8afc43056df06487d	addColumn tableName=REALM		\N	4.16.1	\N	\N	9444747658
4.7.0-KEYCLOAK-7275	keycloak	META-INF/jpa-changelog-4.7.0.xml	2023-11-08 11:59:09.450282	69	EXECUTED	8:6662f8b0b611caa359fcf13bf63b4e24	renameColumn newColumnName=CREATED_ON, oldColumnName=LAST_SESSION_REFRESH, tableName=OFFLINE_USER_SESSION; addNotNullConstraint columnName=CREATED_ON, tableName=OFFLINE_USER_SESSION; addColumn tableName=OFFLINE_USER_SESSION; customChange; createIn...		\N	4.16.1	\N	\N	9444747658
4.8.0-KEYCLOAK-8835	sguilhen@redhat.com	META-INF/jpa-changelog-4.8.0.xml	2023-11-08 11:59:09.454126	70	EXECUTED	8:9e6b8009560f684250bdbdf97670d39e	addNotNullConstraint columnName=SSO_MAX_LIFESPAN_REMEMBER_ME, tableName=REALM; addNotNullConstraint columnName=SSO_IDLE_TIMEOUT_REMEMBER_ME, tableName=REALM		\N	4.16.1	\N	\N	9444747658
authz-7.0.0-KEYCLOAK-10443	psilva@redhat.com	META-INF/jpa-changelog-authz-7.0.0.xml	2023-11-08 11:59:09.456813	71	EXECUTED	8:4223f561f3b8dc655846562b57bb502e	addColumn tableName=RESOURCE_SERVER		\N	4.16.1	\N	\N	9444747658
8.0.0-adding-credential-columns	keycloak	META-INF/jpa-changelog-8.0.0.xml	2023-11-08 11:59:09.460819	72	EXECUTED	8:215a31c398b363ce383a2b301202f29e	addColumn tableName=CREDENTIAL; addColumn tableName=FED_USER_CREDENTIAL		\N	4.16.1	\N	\N	9444747658
8.0.0-updating-credential-data-not-oracle-fixed	keycloak	META-INF/jpa-changelog-8.0.0.xml	2023-11-08 11:59:09.465042	73	EXECUTED	8:83f7a671792ca98b3cbd3a1a34862d3d	update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=FED_USER_CREDENTIAL; update tableName=FED_USER_CREDENTIAL; update tableName=FED_USER_CREDENTIAL		\N	4.16.1	\N	\N	9444747658
8.0.0-updating-credential-data-oracle-fixed	keycloak	META-INF/jpa-changelog-8.0.0.xml	2023-11-08 11:59:09.465862	74	MARK_RAN	8:f58ad148698cf30707a6efbdf8061aa7	update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=CREDENTIAL; update tableName=FED_USER_CREDENTIAL; update tableName=FED_USER_CREDENTIAL; update tableName=FED_USER_CREDENTIAL		\N	4.16.1	\N	\N	9444747658
8.0.0-credential-cleanup-fixed	keycloak	META-INF/jpa-changelog-8.0.0.xml	2023-11-08 11:59:09.475028	75	EXECUTED	8:79e4fd6c6442980e58d52ffc3ee7b19c	dropDefaultValue columnName=COUNTER, tableName=CREDENTIAL; dropDefaultValue columnName=DIGITS, tableName=CREDENTIAL; dropDefaultValue columnName=PERIOD, tableName=CREDENTIAL; dropDefaultValue columnName=ALGORITHM, tableName=CREDENTIAL; dropColumn ...		\N	4.16.1	\N	\N	9444747658
8.0.0-resource-tag-support	keycloak	META-INF/jpa-changelog-8.0.0.xml	2023-11-08 11:59:09.479277	76	EXECUTED	8:87af6a1e6d241ca4b15801d1f86a297d	addColumn tableName=MIGRATION_MODEL; createIndex indexName=IDX_UPDATE_TIME, tableName=MIGRATION_MODEL		\N	4.16.1	\N	\N	9444747658
9.0.0-always-display-client	keycloak	META-INF/jpa-changelog-9.0.0.xml	2023-11-08 11:59:09.482159	77	EXECUTED	8:b44f8d9b7b6ea455305a6d72a200ed15	addColumn tableName=CLIENT		\N	4.16.1	\N	\N	9444747658
9.0.0-drop-constraints-for-column-increase	keycloak	META-INF/jpa-changelog-9.0.0.xml	2023-11-08 11:59:09.483299	78	MARK_RAN	8:2d8ed5aaaeffd0cb004c046b4a903ac5	dropUniqueConstraint constraintName=UK_FRSR6T700S9V50BU18WS5PMT, tableName=RESOURCE_SERVER_PERM_TICKET; dropUniqueConstraint constraintName=UK_FRSR6T700S9V50BU18WS5HA6, tableName=RESOURCE_SERVER_RESOURCE; dropPrimaryKey constraintName=CONSTRAINT_O...		\N	4.16.1	\N	\N	9444747658
9.0.0-increase-column-size-federated-fk	keycloak	META-INF/jpa-changelog-9.0.0.xml	2023-11-08 11:59:09.49968	79	EXECUTED	8:e290c01fcbc275326c511633f6e2acde	modifyDataType columnName=CLIENT_ID, tableName=FED_USER_CONSENT; modifyDataType columnName=CLIENT_REALM_CONSTRAINT, tableName=KEYCLOAK_ROLE; modifyDataType columnName=OWNER, tableName=RESOURCE_SERVER_POLICY; modifyDataType columnName=CLIENT_ID, ta...		\N	4.16.1	\N	\N	9444747658
9.0.0-recreate-constraints-after-column-increase	keycloak	META-INF/jpa-changelog-9.0.0.xml	2023-11-08 11:59:09.501021	80	MARK_RAN	8:c9db8784c33cea210872ac2d805439f8	addNotNullConstraint columnName=CLIENT_ID, tableName=OFFLINE_CLIENT_SESSION; addNotNullConstraint columnName=OWNER, tableName=RESOURCE_SERVER_PERM_TICKET; addNotNullConstraint columnName=REQUESTER, tableName=RESOURCE_SERVER_PERM_TICKET; addNotNull...		\N	4.16.1	\N	\N	9444747658
9.0.1-add-index-to-client.client_id	keycloak	META-INF/jpa-changelog-9.0.1.xml	2023-11-08 11:59:09.505761	81	EXECUTED	8:95b676ce8fc546a1fcfb4c92fae4add5	createIndex indexName=IDX_CLIENT_ID, tableName=CLIENT		\N	4.16.1	\N	\N	9444747658
9.0.1-KEYCLOAK-12579-drop-constraints	keycloak	META-INF/jpa-changelog-9.0.1.xml	2023-11-08 11:59:09.506889	82	MARK_RAN	8:38a6b2a41f5651018b1aca93a41401e5	dropUniqueConstraint constraintName=SIBLING_NAMES, tableName=KEYCLOAK_GROUP		\N	4.16.1	\N	\N	9444747658
9.0.1-KEYCLOAK-12579-add-not-null-constraint	keycloak	META-INF/jpa-changelog-9.0.1.xml	2023-11-08 11:59:09.510884	83	EXECUTED	8:3fb99bcad86a0229783123ac52f7609c	addNotNullConstraint columnName=PARENT_GROUP, tableName=KEYCLOAK_GROUP		\N	4.16.1	\N	\N	9444747658
9.0.1-KEYCLOAK-12579-recreate-constraints	keycloak	META-INF/jpa-changelog-9.0.1.xml	2023-11-08 11:59:09.512101	84	MARK_RAN	8:64f27a6fdcad57f6f9153210f2ec1bdb	addUniqueConstraint constraintName=SIBLING_NAMES, tableName=KEYCLOAK_GROUP		\N	4.16.1	\N	\N	9444747658
9.0.1-add-index-to-events	keycloak	META-INF/jpa-changelog-9.0.1.xml	2023-11-08 11:59:09.516756	85	EXECUTED	8:ab4f863f39adafd4c862f7ec01890abc	createIndex indexName=IDX_EVENT_TIME, tableName=EVENT_ENTITY		\N	4.16.1	\N	\N	9444747658
map-remove-ri	keycloak	META-INF/jpa-changelog-11.0.0.xml	2023-11-08 11:59:09.521367	86	EXECUTED	8:13c419a0eb336e91ee3a3bf8fda6e2a7	dropForeignKeyConstraint baseTableName=REALM, constraintName=FK_TRAF444KK6QRKMS7N56AIWQ5Y; dropForeignKeyConstraint baseTableName=KEYCLOAK_ROLE, constraintName=FK_KJHO5LE2C0RAL09FL8CM9WFW9		\N	4.16.1	\N	\N	9444747658
map-remove-ri	keycloak	META-INF/jpa-changelog-12.0.0.xml	2023-11-08 11:59:09.527097	87	EXECUTED	8:e3fb1e698e0471487f51af1ed80fe3ac	dropForeignKeyConstraint baseTableName=REALM_DEFAULT_GROUPS, constraintName=FK_DEF_GROUPS_GROUP; dropForeignKeyConstraint baseTableName=REALM_DEFAULT_ROLES, constraintName=FK_H4WPD7W4HSOOLNI3H0SW7BTJE; dropForeignKeyConstraint baseTableName=CLIENT...		\N	4.16.1	\N	\N	9444747658
12.1.0-add-realm-localization-table	keycloak	META-INF/jpa-changelog-12.0.0.xml	2023-11-08 11:59:09.533367	88	EXECUTED	8:babadb686aab7b56562817e60bf0abd0	createTable tableName=REALM_LOCALIZATIONS; addPrimaryKey tableName=REALM_LOCALIZATIONS		\N	4.16.1	\N	\N	9444747658
default-roles	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.538868	89	EXECUTED	8:72d03345fda8e2f17093d08801947773	addColumn tableName=REALM; customChange		\N	4.16.1	\N	\N	9444747658
default-roles-cleanup	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.544756	90	EXECUTED	8:61c9233951bd96ffecd9ba75f7d978a4	dropTable tableName=REALM_DEFAULT_ROLES; dropTable tableName=CLIENT_DEFAULT_ROLES		\N	4.16.1	\N	\N	9444747658
13.0.0-KEYCLOAK-16844	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.548817	91	EXECUTED	8:ea82e6ad945cec250af6372767b25525	createIndex indexName=IDX_OFFLINE_USS_PRELOAD, tableName=OFFLINE_USER_SESSION		\N	4.16.1	\N	\N	9444747658
map-remove-ri-13.0.0	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.554396	92	EXECUTED	8:d3f4a33f41d960ddacd7e2ef30d126b3	dropForeignKeyConstraint baseTableName=DEFAULT_CLIENT_SCOPE, constraintName=FK_R_DEF_CLI_SCOPE_SCOPE; dropForeignKeyConstraint baseTableName=CLIENT_SCOPE_CLIENT, constraintName=FK_C_CLI_SCOPE_SCOPE; dropForeignKeyConstraint baseTableName=CLIENT_SC...		\N	4.16.1	\N	\N	9444747658
13.0.0-KEYCLOAK-17992-drop-constraints	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.555474	93	MARK_RAN	8:1284a27fbd049d65831cb6fc07c8a783	dropPrimaryKey constraintName=C_CLI_SCOPE_BIND, tableName=CLIENT_SCOPE_CLIENT; dropIndex indexName=IDX_CLSCOPE_CL, tableName=CLIENT_SCOPE_CLIENT; dropIndex indexName=IDX_CL_CLSCOPE, tableName=CLIENT_SCOPE_CLIENT		\N	4.16.1	\N	\N	9444747658
13.0.0-increase-column-size-federated	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.561747	94	EXECUTED	8:9d11b619db2ae27c25853b8a37cd0dea	modifyDataType columnName=CLIENT_ID, tableName=CLIENT_SCOPE_CLIENT; modifyDataType columnName=SCOPE_ID, tableName=CLIENT_SCOPE_CLIENT		\N	4.16.1	\N	\N	9444747658
13.0.0-KEYCLOAK-17992-recreate-constraints	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.562753	95	MARK_RAN	8:3002bb3997451bb9e8bac5c5cd8d6327	addNotNullConstraint columnName=CLIENT_ID, tableName=CLIENT_SCOPE_CLIENT; addNotNullConstraint columnName=SCOPE_ID, tableName=CLIENT_SCOPE_CLIENT; addPrimaryKey constraintName=C_CLI_SCOPE_BIND, tableName=CLIENT_SCOPE_CLIENT; createIndex indexName=...		\N	4.16.1	\N	\N	9444747658
json-string-accomodation-fixed	keycloak	META-INF/jpa-changelog-13.0.0.xml	2023-11-08 11:59:09.56693	96	EXECUTED	8:dfbee0d6237a23ef4ccbb7a4e063c163	addColumn tableName=REALM_ATTRIBUTE; update tableName=REALM_ATTRIBUTE; dropColumn columnName=VALUE, tableName=REALM_ATTRIBUTE; renameColumn newColumnName=VALUE, oldColumnName=VALUE_NEW, tableName=REALM_ATTRIBUTE		\N	4.16.1	\N	\N	9444747658
14.0.0-KEYCLOAK-11019	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.573862	97	EXECUTED	8:75f3e372df18d38c62734eebb986b960	createIndex indexName=IDX_OFFLINE_CSS_PRELOAD, tableName=OFFLINE_CLIENT_SESSION; createIndex indexName=IDX_OFFLINE_USS_BY_USER, tableName=OFFLINE_USER_SESSION; createIndex indexName=IDX_OFFLINE_USS_BY_USERSESS, tableName=OFFLINE_USER_SESSION		\N	4.16.1	\N	\N	9444747658
14.0.0-KEYCLOAK-18286	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.5749	98	MARK_RAN	8:7fee73eddf84a6035691512c85637eef	createIndex indexName=IDX_CLIENT_ATT_BY_NAME_VALUE, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
14.0.0-KEYCLOAK-18286-revert	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.583888	99	MARK_RAN	8:7a11134ab12820f999fbf3bb13c3adc8	dropIndex indexName=IDX_CLIENT_ATT_BY_NAME_VALUE, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
14.0.0-KEYCLOAK-18286-supported-dbs	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.588847	100	EXECUTED	8:c0f6eaac1f3be773ffe54cb5b8482b70	createIndex indexName=IDX_CLIENT_ATT_BY_NAME_VALUE, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
14.0.0-KEYCLOAK-18286-unsupported-dbs	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.590114	101	MARK_RAN	8:18186f0008b86e0f0f49b0c4d0e842ac	createIndex indexName=IDX_CLIENT_ATT_BY_NAME_VALUE, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
KEYCLOAK-17267-add-index-to-user-attributes	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.595326	102	EXECUTED	8:09c2780bcb23b310a7019d217dc7b433	createIndex indexName=IDX_USER_ATTRIBUTE_NAME, tableName=USER_ATTRIBUTE		\N	4.16.1	\N	\N	9444747658
KEYCLOAK-18146-add-saml-art-binding-identifier	keycloak	META-INF/jpa-changelog-14.0.0.xml	2023-11-08 11:59:09.599395	103	EXECUTED	8:276a44955eab693c970a42880197fff2	customChange		\N	4.16.1	\N	\N	9444747658
15.0.0-KEYCLOAK-18467	keycloak	META-INF/jpa-changelog-15.0.0.xml	2023-11-08 11:59:09.603035	104	EXECUTED	8:ba8ee3b694d043f2bfc1a1079d0760d7	addColumn tableName=REALM_LOCALIZATIONS; update tableName=REALM_LOCALIZATIONS; dropColumn columnName=TEXTS, tableName=REALM_LOCALIZATIONS; renameColumn newColumnName=TEXTS, oldColumnName=TEXTS_NEW, tableName=REALM_LOCALIZATIONS; addNotNullConstrai...		\N	4.16.1	\N	\N	9444747658
17.0.0-9562	keycloak	META-INF/jpa-changelog-17.0.0.xml	2023-11-08 11:59:09.606431	105	EXECUTED	8:5e06b1d75f5d17685485e610c2851b17	createIndex indexName=IDX_USER_SERVICE_ACCOUNT, tableName=USER_ENTITY		\N	4.16.1	\N	\N	9444747658
18.0.0-10625-IDX_ADMIN_EVENT_TIME	keycloak	META-INF/jpa-changelog-18.0.0.xml	2023-11-08 11:59:09.610183	106	EXECUTED	8:4b80546c1dc550ac552ee7b24a4ab7c0	createIndex indexName=IDX_ADMIN_EVENT_TIME, tableName=ADMIN_EVENT_ENTITY		\N	4.16.1	\N	\N	9444747658
19.0.0-10135	keycloak	META-INF/jpa-changelog-19.0.0.xml	2023-11-08 11:59:09.613509	107	EXECUTED	8:af510cd1bb2ab6339c45372f3e491696	customChange		\N	4.16.1	\N	\N	9444747658
20.0.0-12964-supported-dbs	keycloak	META-INF/jpa-changelog-20.0.0.xml	2023-11-08 11:59:09.617244	108	EXECUTED	8:05c99fc610845ef66ee812b7921af0ef	createIndex indexName=IDX_GROUP_ATT_BY_NAME_VALUE, tableName=GROUP_ATTRIBUTE		\N	4.16.1	\N	\N	9444747658
20.0.0-12964-unsupported-dbs	keycloak	META-INF/jpa-changelog-20.0.0.xml	2023-11-08 11:59:09.61832	109	MARK_RAN	8:314e803baf2f1ec315b3464e398b8247	createIndex indexName=IDX_GROUP_ATT_BY_NAME_VALUE, tableName=GROUP_ATTRIBUTE		\N	4.16.1	\N	\N	9444747658
client-attributes-string-accomodation-fixed	keycloak	META-INF/jpa-changelog-20.0.0.xml	2023-11-08 11:59:09.622734	110	EXECUTED	8:56e4677e7e12556f70b604c573840100	addColumn tableName=CLIENT_ATTRIBUTES; update tableName=CLIENT_ATTRIBUTES; dropColumn columnName=VALUE, tableName=CLIENT_ATTRIBUTES; renameColumn newColumnName=VALUE, oldColumnName=VALUE_NEW, tableName=CLIENT_ATTRIBUTES		\N	4.16.1	\N	\N	9444747658
21.0.2-17277	keycloak	META-INF/jpa-changelog-21.0.2.xml	2023-11-08 11:59:09.626919	111	EXECUTED	8:8806cb33d2a546ce770384bf98cf6eac	customChange		\N	4.16.1	\N	\N	9444747658
21.1.0-19404	keycloak	META-INF/jpa-changelog-21.1.0.xml	2023-11-08 11:59:09.643687	112	EXECUTED	8:fdb2924649d30555ab3a1744faba4928	modifyDataType columnName=DECISION_STRATEGY, tableName=RESOURCE_SERVER_POLICY; modifyDataType columnName=LOGIC, tableName=RESOURCE_SERVER_POLICY; modifyDataType columnName=POLICY_ENFORCE_MODE, tableName=RESOURCE_SERVER		\N	4.16.1	\N	\N	9444747658
21.1.0-19404-2	keycloak	META-INF/jpa-changelog-21.1.0.xml	2023-11-08 11:59:09.644822	113	MARK_RAN	8:1c96cc2b10903bd07a03670098d67fd6	addColumn tableName=RESOURCE_SERVER_POLICY; update tableName=RESOURCE_SERVER_POLICY; dropColumn columnName=DECISION_STRATEGY, tableName=RESOURCE_SERVER_POLICY; renameColumn newColumnName=DECISION_STRATEGY, oldColumnName=DECISION_STRATEGY_NEW, tabl...		\N	4.16.1	\N	\N	9444747658
\.


--
-- TOC entry 4172 (class 0 OID 17213)
-- Dependencies: 241
-- Data for Name: databasechangeloglock; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.databasechangeloglock (id, locked, lockgranted, lockedby) FROM stdin;
1	f	\N	\N
1000	f	\N	\N
1001	f	\N	\N
\.


--
-- TOC entry 4173 (class 0 OID 17216)
-- Dependencies: 242
-- Data for Name: default_client_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.default_client_scope (realm_id, scope_id, default_scope) FROM stdin;
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ce4ad9cf-f539-4a87-95b3-f8acb3049f30	f
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	381f4fba-f8b9-438e-9b70-9bb069aa51d5	t
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	3598bb04-1a67-452f-b34d-a5c36dd4eb53	t
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	7160e6ff-ed27-4ac7-846f-98ebd10151f4	t
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	c6422b16-9a88-49e7-858c-f9c1ceff2626	f
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d546d0c6-e9c3-480a-b23a-ca089a8c56c4	f
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	4a13fdd6-8e1e-4143-b515-fa89eebba815	t
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	76f71b6c-c13c-4fb2-a13a-26bf7ae62391	t
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	72ee10f6-18b1-4564-997e-429dafbf100e	f
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	d32ceed5-4174-4c10-80bc-201999be4f35	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	c74dcafe-3ab8-49ce-836a-5ae3ed7116bc	f
91b6368f-f02a-4e5b-8d27-20da1c2372ce	8aa2ed33-fe05-404b-b425-fe52206731db	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	c691ec26-d6aa-4493-85c7-c647ed519110	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	499cfcc7-8331-45dd-a88b-c6231ea3220a	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	2c0ed2c7-9687-4f6d-a759-1d24e61629af	f
91b6368f-f02a-4e5b-8d27-20da1c2372ce	11dbd67d-4ca0-4530-9189-306e07e1dd3e	f
91b6368f-f02a-4e5b-8d27-20da1c2372ce	871d7428-9633-4d5e-9eb2-fc6bf327f482	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	c8537f7f-9331-4e3b-b00a-5ddd99090e4a	t
91b6368f-f02a-4e5b-8d27-20da1c2372ce	cee7c969-b9b9-4950-b20c-4a9e8a8abf35	f
91b6368f-f02a-4e5b-8d27-20da1c2372ce	680c65ca-f619-4a7b-8f5b-8c0305a67977	t
\.


--
-- TOC entry 4174 (class 0 OID 17220)
-- Dependencies: 243
-- Data for Name: event_entity; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.event_entity (id, client_id, details_json, error, ip_address, realm_id, session_id, event_time, type, user_id) FROM stdin;
a49b8375-c028-4644-8a0e-f0418440a072	ewallet-cli-client	{"auth_method":"openid-connect","grant_type":"password","client_auth_method":"client-secret","username":"8867739702"}	invalid_user_credentials	172.29.0.1	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	1700198649156	LOGIN_ERROR	1ee0d8c5-42a2-49b1-acbf-24bfdc6c17b9
3c4dec89-baf0-4e53-ae77-0bce473da230	ewallet-dev-client	{"grant_type":"client_credentials"}	client_not_found	172.29.0.1	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	1701067813205	CLIENT_LOGIN_ERROR	\N
65f92daf-06f1-4431-9b41-88f97ecdefde	ewallet-dev-client	{"grant_type":"client_credentials"}	client_not_found	172.29.0.1	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	1701067864344	CLIENT_LOGIN_ERROR	\N
a3899b99-5ab4-46a3-94c0-ae47f0192515	ewallet-dev-client	{"grant_type":"client_credentials"}	client_not_found	172.29.0.1	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	1701067891642	CLIENT_LOGIN_ERROR	\N
\.


--
-- TOC entry 4175 (class 0 OID 17225)
-- Dependencies: 244
-- Data for Name: fed_user_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_attribute (id, name, user_id, realm_id, storage_provider_id, value) FROM stdin;
\.


--
-- TOC entry 4176 (class 0 OID 17230)
-- Dependencies: 245
-- Data for Name: fed_user_consent; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_consent (id, client_id, user_id, realm_id, storage_provider_id, created_date, last_updated_date, client_storage_provider, external_client_id) FROM stdin;
\.


--
-- TOC entry 4177 (class 0 OID 17235)
-- Dependencies: 246
-- Data for Name: fed_user_consent_cl_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_consent_cl_scope (user_consent_id, scope_id) FROM stdin;
\.


--
-- TOC entry 4178 (class 0 OID 17238)
-- Dependencies: 247
-- Data for Name: fed_user_credential; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_credential (id, salt, type, created_date, user_id, realm_id, storage_provider_id, user_label, secret_data, credential_data, priority) FROM stdin;
\.


--
-- TOC entry 4179 (class 0 OID 17243)
-- Dependencies: 248
-- Data for Name: fed_user_group_membership; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_group_membership (group_id, user_id, realm_id, storage_provider_id) FROM stdin;
\.


--
-- TOC entry 4180 (class 0 OID 17246)
-- Dependencies: 249
-- Data for Name: fed_user_required_action; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_required_action (required_action, user_id, realm_id, storage_provider_id) FROM stdin;
\.


--
-- TOC entry 4181 (class 0 OID 17252)
-- Dependencies: 250
-- Data for Name: fed_user_role_mapping; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.fed_user_role_mapping (role_id, user_id, realm_id, storage_provider_id) FROM stdin;
\.


--
-- TOC entry 4182 (class 0 OID 17255)
-- Dependencies: 251
-- Data for Name: federated_identity; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.federated_identity (identity_provider, realm_id, federated_user_id, federated_username, token, user_id) FROM stdin;
\.


--
-- TOC entry 4183 (class 0 OID 17260)
-- Dependencies: 252
-- Data for Name: federated_user; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.federated_user (id, storage_provider_id, realm_id) FROM stdin;
\.


--
-- TOC entry 4184 (class 0 OID 17265)
-- Dependencies: 253
-- Data for Name: group_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.group_attribute (id, name, value, group_id) FROM stdin;
\.


--
-- TOC entry 4185 (class 0 OID 17271)
-- Dependencies: 254
-- Data for Name: group_role_mapping; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.group_role_mapping (role_id, group_id) FROM stdin;
\.


--
-- TOC entry 4186 (class 0 OID 17274)
-- Dependencies: 255
-- Data for Name: identity_provider; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.identity_provider (internal_id, enabled, provider_alias, provider_id, store_token, authenticate_by_default, realm_id, add_token_role, trust_email, first_broker_login_flow_id, post_broker_login_flow_id, provider_display_name, link_only) FROM stdin;
\.


--
-- TOC entry 4187 (class 0 OID 17285)
-- Dependencies: 256
-- Data for Name: identity_provider_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.identity_provider_config (identity_provider_id, value, name) FROM stdin;
\.


--
-- TOC entry 4188 (class 0 OID 17290)
-- Dependencies: 257
-- Data for Name: identity_provider_mapper; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.identity_provider_mapper (id, name, idp_alias, idp_mapper_name, realm_id) FROM stdin;
\.


--
-- TOC entry 4189 (class 0 OID 17295)
-- Dependencies: 258
-- Data for Name: idp_mapper_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.idp_mapper_config (idp_mapper_id, value, name) FROM stdin;
\.


--
-- TOC entry 4190 (class 0 OID 17300)
-- Dependencies: 259
-- Data for Name: keycloak_group; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.keycloak_group (id, name, parent_group, realm_id) FROM stdin;
a929b580-7cf5-4047-bc11-4effccf19165	ewallet-admin	 	91b6368f-f02a-4e5b-8d27-20da1c2372ce
49a04ef5-43df-42d2-81c1-6a37b1da4a23	ewallet-enduser	 	91b6368f-f02a-4e5b-8d27-20da1c2372ce
d1df9004-c74f-4ae6-89c9-e1e8c10dc60c	uppcl.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
378cf1b3-cb5d-4e39-8456-20c2b12b2957	uppcl.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
b919a93e-000e-4a79-9caf-7c3e26de9d69	ibkartv3.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
5e29d419-b717-4dd8-b022-ff5c4f9c9d53	ibkartv3.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
977f7e71-68c8-4828-bb7b-1b6838848618	ONDC.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
eaa6f2b0-97f4-4766-be77-b19de6ebb465	ONDC.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
b339d745-1a33-4107-8950-75b012c89e03	ibkart.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
61116a71-1d0e-4e2d-8277-2eaac6de2000	ibkart.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
84269e7f-8bd6-4a2c-88ab-08b5e541fda5	bot.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
cf347cc1-6d35-4228-be7a-e0b3dfd3187c	bot.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
5c97e955-9fd8-45a3-8226-f4362a0edc74	nearex.admin	a929b580-7cf5-4047-bc11-4effccf19165	91b6368f-f02a-4e5b-8d27-20da1c2372ce
501e874d-5b08-4bf5-a79c-62daaf129ab5	nearex.enduser	49a04ef5-43df-42d2-81c1-6a37b1da4a23	91b6368f-f02a-4e5b-8d27-20da1c2372ce
\.


--
-- TOC entry 4191 (class 0 OID 17303)
-- Dependencies: 260
-- Data for Name: keycloak_role; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.keycloak_role (id, client_realm_constraint, client_role, description, name, realm_id, client, realm) FROM stdin;
9aaf53d1-0505-46c4-bd28-caf90f942e26	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	${role_default-roles}	default-roles-master	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	\N
cc8b0dba-4db5-4251-963d-c5853f01f1ce	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	${role_create-realm}	create-realm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	\N
f209b927-a5ca-49cd-8823-a9ddb0dafac0	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_create-client}	create-client	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
4f709371-e7e3-42c9-9ea5-8950e6fc5caf	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-realm}	view-realm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
03b1d3c6-1e2f-42d7-875b-1819bd941dc3	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-users}	view-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
96f8acc8-144b-433c-bade-93393af17820	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-clients}	view-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
c2815273-4de1-4b64-b146-87407884b9ed	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-events}	view-events	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
cab8aeae-46e0-4b1f-9e37-faafad40fd6f	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-identity-providers}	view-identity-providers	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
e3f071ac-806a-4826-9b95-31ad11a94373	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_view-authorization}	view-authorization	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
eee4aee1-77af-4f08-a2ad-9df2ba9f7ff3	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-realm}	manage-realm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
c3c2df40-cdc1-424c-97bb-8192e9e19974	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-users}	manage-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
4a76bcb8-81dc-4c0d-84e2-d9eeb737e85b	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-clients}	manage-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
635f9a24-1bec-4414-a26b-89f760f055d6	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-events}	manage-events	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
6721760a-ebbb-4e5f-baa7-23ca556f6349	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-identity-providers}	manage-identity-providers	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
6fa33a70-6928-4c2b-b466-d8e30ad05cae	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_manage-authorization}	manage-authorization	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
bf8704d5-6b3a-4758-a51b-764928cad4b7	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_query-users}	query-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
17dfa8dd-46de-4b34-8bcb-0fc1c8e7bb7c	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_query-clients}	query-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
ea572503-4e00-4ed1-8cc3-e4af483aef23	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_query-realms}	query-realms	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
98433947-9f4f-4b5e-ba52-054083394a41	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	${role_admin}	admin	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	\N
75e508aa-baa2-45c7-9809-5d5766689b3b	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_query-groups}	query-groups	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
c49354d3-61b0-42b4-b5ac-bad58da03174	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_view-profile}	view-profile	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
817a2e98-5a0b-4022-a36e-71111fa9d7be	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_manage-account}	manage-account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
f7b785d6-d5ce-4809-9e6d-6fc8e22f226f	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_manage-account-links}	manage-account-links	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
5937d619-c37c-4e0d-af39-16bf7db47c8d	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_view-applications}	view-applications	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
13f2f225-989c-4675-9a11-6553b80dc736	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_view-consent}	view-consent	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
a1c84256-ae2c-4597-b36b-52440c264bb6	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_manage-consent}	manage-consent	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
b5ae25d4-01c7-46db-aab7-a4f6bc392045	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_view-groups}	view-groups	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
b09cdf3e-d4ad-4e65-b806-7be34e7a836a	fbf96de2-0cba-41c0-a16e-a72847b30ec7	t	${role_delete-account}	delete-account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	fbf96de2-0cba-41c0-a16e-a72847b30ec7	\N
6d1080e0-8104-46d5-8301-d64857b86b59	906251b3-a204-4f52-a3d2-91730c88c912	t	${role_read-token}	read-token	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	906251b3-a204-4f52-a3d2-91730c88c912	\N
4270b29f-80bf-476d-8bda-a80ef6e982ad	a3527544-6fee-43dc-ada4-6a837c417f79	t	${role_impersonation}	impersonation	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	a3527544-6fee-43dc-ada4-6a837c417f79	\N
4937246f-8c4b-49da-af40-69c64b20bf3f	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	${role_offline-access}	offline_access	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	\N
4da5261a-669c-4281-b2ec-b05e9292a4b5	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	${role_uma_authorization}	uma_authorization	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	\N	\N
d8c5e45d-a096-4e15-928d-c1ac4f013147	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f	${role_default-roles}	default-roles-ewallet	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	\N
68a2614e-7d2d-4d49-b3ab-1ddddfb7dab2	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_create-client}	create-client	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
e70f9c29-e84a-4a64-bf9c-b1a6234cae2c	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-realm}	view-realm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
f7bac543-d8cc-4555-be77-9acd7b7fd908	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-users}	view-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
04a8ea47-eb71-45e7-b39d-73771ff48beb	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-clients}	view-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
802a340a-f663-40f5-9f6a-36354b44c3a3	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-events}	view-events	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
4a672d17-ce87-4178-baea-06bb46c3cec1	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-identity-providers}	view-identity-providers	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
b30178a4-cf01-496a-86db-81b53152732e	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_view-authorization}	view-authorization	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
835f30f7-b230-4ebc-8bc8-4f1bf0b4f11b	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-realm}	manage-realm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
820b9a9b-2c71-4226-8158-31d1a7543a82	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-users}	manage-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
013fe034-df21-48b6-9c33-04973f5763c5	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-clients}	manage-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
00249b89-5694-4c7b-85ef-2fc078fa61de	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-events}	manage-events	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
610de627-3313-4272-bb0c-49cfea89b250	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-identity-providers}	manage-identity-providers	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
3ce218e7-0701-45c1-9d23-3e77a576e1db	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_manage-authorization}	manage-authorization	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
312a9626-04d5-4eed-af94-7e3d04e993f7	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_query-users}	query-users	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
1776d96e-dcd4-437b-9ef2-3e74fe43c335	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_query-clients}	query-clients	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
8192ff50-dbb1-44a5-90fd-124e7970aa93	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_query-realms}	query-realms	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
d23a2b9f-92f8-457f-8563-87ddeb90a2b8	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_query-groups}	query-groups	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
5a19c142-dcdc-4dce-99d0-dc1003430f70	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_realm-admin}	realm-admin	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
14f02357-36a4-4afe-a524-8c567db39451	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_create-client}	create-client	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
156a14fb-261c-4bd6-95a5-7584fa85fafd	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-realm}	view-realm	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-users}	view-users	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
9e371d9c-ffea-4b79-83d2-1c20b872a1d5	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-clients}	view-clients	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
65420526-8bb6-4a21-a900-ed7e14f4cfaf	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-events}	view-events	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
5986b6f8-6876-4c03-8af2-942ea7402e4e	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-identity-providers}	view-identity-providers	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
89fbef37-0e96-49b8-9939-dd1a57a5163b	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_view-authorization}	view-authorization	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
0940ba28-50bf-42d5-95b7-20792af46f82	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-realm}	manage-realm	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
4230889f-cffc-4490-984a-9d730bccde98	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-users}	manage-users	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
5b58ae8f-48ba-453c-99f4-bf5229430c65	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-clients}	manage-clients	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
065622fb-0985-4c74-9916-46b3c1218e41	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-events}	manage-events	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
e328bce9-2bab-43ee-b232-2cf206428589	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-identity-providers}	manage-identity-providers	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
3e02b97e-052b-48f8-b9b7-9ceedd39094a	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_manage-authorization}	manage-authorization	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
a49b8441-d99a-4cdc-9a22-af382d9d0ac1	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_query-users}	query-users	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
782c4764-8359-4c1c-9ace-26e0155067e2	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_query-clients}	query-clients	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
15e28fea-a513-42eb-9f90-d97892f6a661	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_query-realms}	query-realms	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
42bb4424-9d6c-425f-ab0c-088d05b990f0	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_query-groups}	query-groups	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
df16a083-8e39-4a25-b360-f185234422ca	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_view-profile}	view-profile	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
b23b58a3-b84c-4817-95ee-c9e253c29baf	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_manage-account}	manage-account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
94193953-57fd-42da-a9eb-74f28354f93a	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_manage-account-links}	manage-account-links	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
e7ed9d4c-ea0b-4143-9ab1-92ca86cb6517	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_view-applications}	view-applications	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
727e6380-eec2-4065-8995-5c1309cf0cac	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_view-consent}	view-consent	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
778f87d7-602b-4db7-a2e8-94115d3bea42	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_manage-consent}	manage-consent	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
ebb30c7b-0393-4ca1-9760-e7805e5a18a9	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_view-groups}	view-groups	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
59d52a28-65f1-4093-915f-24146e356957	5c160694-36da-4b50-b5d4-40a850a0742e	t	${role_delete-account}	delete-account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5c160694-36da-4b50-b5d4-40a850a0742e	\N
d1801470-35b2-4f12-8059-c29ee422107a	ae5a42c5-047b-45ce-a7c8-08be461cb061	t	${role_impersonation}	impersonation	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	ae5a42c5-047b-45ce-a7c8-08be461cb061	\N
67232ca4-983a-4b47-af6c-575f6142975c	16b5819e-8457-41ad-814a-a7569640bb50	t	${role_impersonation}	impersonation	91b6368f-f02a-4e5b-8d27-20da1c2372ce	16b5819e-8457-41ad-814a-a7569640bb50	\N
6385c51a-58cd-470c-9945-fc2db57fd68e	9966846b-a7aa-4faf-b259-3ef55d70fd39	t	${role_read-token}	read-token	91b6368f-f02a-4e5b-8d27-20da1c2372ce	9966846b-a7aa-4faf-b259-3ef55d70fd39	\N
592ece23-9866-4e4b-9c75-b8443176c72a	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f	${role_offline-access}	offline_access	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	\N
f66d08c6-bf87-47ea-8d8d-a2d69a375aa3	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f	${role_uma_authorization}	uma_authorization	91b6368f-f02a-4e5b-8d27-20da1c2372ce	\N	\N
\.


--
-- TOC entry 4192 (class 0 OID 17309)
-- Dependencies: 261
-- Data for Name: migration_model; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.migration_model (id, version, update_time) FROM stdin;
lil6f	21.1.1	1699444749
\.


--
-- TOC entry 4193 (class 0 OID 17313)
-- Dependencies: 262
-- Data for Name: offline_client_session; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.offline_client_session (user_session_id, client_id, offline_flag, "timestamp", data, client_storage_provider, external_client_id) FROM stdin;
\.


--
-- TOC entry 4194 (class 0 OID 17320)
-- Dependencies: 263
-- Data for Name: offline_user_session; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.offline_user_session (user_session_id, user_id, realm_id, created_on, offline_flag, data, last_session_refresh) FROM stdin;
\.


--
-- TOC entry 4195 (class 0 OID 17326)
-- Dependencies: 264
-- Data for Name: policy_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.policy_config (policy_id, name, value) FROM stdin;
\.


--
-- TOC entry 4196 (class 0 OID 17331)
-- Dependencies: 265
-- Data for Name: protocol_mapper; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.protocol_mapper (id, name, protocol, protocol_mapper_name, client_id, client_scope_id) FROM stdin;
19db01ca-d54b-4496-b804-ceffd9d63d22	audience resolve	openid-connect	oidc-audience-resolve-mapper	2df1bef9-57cf-4b20-8103-f80c0fced836	\N
2f182891-0d3e-416b-8838-12b46e60762c	locale	openid-connect	oidc-usermodel-attribute-mapper	090d26bc-cabc-46d3-8f83-1e27ee4f99ff	\N
89c4e0ec-abf5-40d7-99da-b036bb387a1b	role list	saml	saml-role-list-mapper	\N	381f4fba-f8b9-438e-9b70-9bb069aa51d5
5fcfc14c-f2ba-4db9-925b-c45a2b3d272e	full name	openid-connect	oidc-full-name-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	family name	openid-connect	oidc-usermodel-property-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	given name	openid-connect	oidc-usermodel-property-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
d35ab3ac-50fd-4f21-9964-e4894c83f301	middle name	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	nickname	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
927062fb-eb54-4053-a5d2-d80747f0c4e5	username	openid-connect	oidc-usermodel-property-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	profile	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	picture	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	website	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
34640bba-c836-4d6e-a436-b695fd1c948a	gender	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
583f714a-822b-4bf2-8c2c-b07eac8a83f0	birthdate	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
d4bd9808-f191-401b-aed4-e725676a62f1	zoneinfo	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	locale	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
4bce379c-3335-444a-9e04-249ece432149	updated at	openid-connect	oidc-usermodel-attribute-mapper	\N	3598bb04-1a67-452f-b34d-a5c36dd4eb53
f84bd653-ca05-42ac-aea5-d49800bac1c8	email	openid-connect	oidc-usermodel-property-mapper	\N	7160e6ff-ed27-4ac7-846f-98ebd10151f4
bce81b0c-533b-49ee-a274-636a7a0bf7a8	email verified	openid-connect	oidc-usermodel-property-mapper	\N	7160e6ff-ed27-4ac7-846f-98ebd10151f4
603fa51e-cff9-4120-ba2c-a7327f62f43d	address	openid-connect	oidc-address-mapper	\N	c6422b16-9a88-49e7-858c-f9c1ceff2626
90245ff9-20c4-423c-890a-8abd36b2d169	phone number	openid-connect	oidc-usermodel-attribute-mapper	\N	d546d0c6-e9c3-480a-b23a-ca089a8c56c4
7e287433-abd5-4c7e-9080-b58d196c9c58	phone number verified	openid-connect	oidc-usermodel-attribute-mapper	\N	d546d0c6-e9c3-480a-b23a-ca089a8c56c4
62802262-f17e-4950-acf3-efe06b5886f0	realm roles	openid-connect	oidc-usermodel-realm-role-mapper	\N	4a13fdd6-8e1e-4143-b515-fa89eebba815
066dff1b-b506-4189-bbbb-ef3236fadf70	client roles	openid-connect	oidc-usermodel-client-role-mapper	\N	4a13fdd6-8e1e-4143-b515-fa89eebba815
62d6908d-8fa4-416d-9f00-953fce64f73e	audience resolve	openid-connect	oidc-audience-resolve-mapper	\N	4a13fdd6-8e1e-4143-b515-fa89eebba815
90fbc78f-1cb9-47b4-9b4d-aceecc0ec1c4	allowed web origins	openid-connect	oidc-allowed-origins-mapper	\N	76f71b6c-c13c-4fb2-a13a-26bf7ae62391
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	upn	openid-connect	oidc-usermodel-property-mapper	\N	72ee10f6-18b1-4564-997e-429dafbf100e
f1bebd80-eb96-4e06-aab4-2f270146f984	groups	openid-connect	oidc-usermodel-realm-role-mapper	\N	72ee10f6-18b1-4564-997e-429dafbf100e
3d08a25f-52f0-49f0-a6ff-c259a62c1c1c	acr loa level	openid-connect	oidc-acr-mapper	\N	d32ceed5-4174-4c10-80bc-201999be4f35
c6fa39f9-0d8c-4aa7-92da-490f8ed561bb	audience resolve	openid-connect	oidc-audience-resolve-mapper	4801f7db-6f2d-405c-9bf8-2690514d6546	\N
efae20d5-bca9-4ac3-89fc-1436732ff18d	role list	saml	saml-role-list-mapper	\N	8aa2ed33-fe05-404b-b425-fe52206731db
26d4cc39-4e04-4189-8128-be9e3d203af8	full name	openid-connect	oidc-full-name-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
fc8c7eec-0ab3-4e81-9c0f-08999028324b	family name	openid-connect	oidc-usermodel-property-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
0ac57a9b-7838-40e0-8fed-a5882dc0c256	given name	openid-connect	oidc-usermodel-property-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
c8625e8c-41d3-47e3-82ea-b3f1b495a807	middle name	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	nickname	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	username	openid-connect	oidc-usermodel-property-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
8ed89070-4a74-4fd8-ba16-add0d99c4d25	profile	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	picture	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
83f4b20d-4bb9-45fa-a70a-1fee7226194b	website	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
6f1e123d-5d83-4f10-a34a-294f9aec4087	gender	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
f468576e-be36-40da-bc10-6f715e1ab37b	birthdate	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
ea71c774-6985-4e15-af4a-8c99fd363ad2	zoneinfo	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
0563678d-3cbd-4ffa-8985-2cb26533b48d	locale	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	updated at	openid-connect	oidc-usermodel-attribute-mapper	\N	c691ec26-d6aa-4493-85c7-c647ed519110
7692e992-b756-4fe3-abef-5e16052459e9	email	openid-connect	oidc-usermodel-property-mapper	\N	499cfcc7-8331-45dd-a88b-c6231ea3220a
3c721671-f565-4e61-8b24-982e41cef214	email verified	openid-connect	oidc-usermodel-property-mapper	\N	499cfcc7-8331-45dd-a88b-c6231ea3220a
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	address	openid-connect	oidc-address-mapper	\N	2c0ed2c7-9687-4f6d-a759-1d24e61629af
fb49ac08-0a80-4869-a661-013a0a9cb495	phone number	openid-connect	oidc-usermodel-attribute-mapper	\N	11dbd67d-4ca0-4530-9189-306e07e1dd3e
a84ab67b-7286-4689-89ed-3cf15c689f2c	phone number verified	openid-connect	oidc-usermodel-attribute-mapper	\N	11dbd67d-4ca0-4530-9189-306e07e1dd3e
dceaeebe-da8d-4fe7-b25b-350171a61421	realm roles	openid-connect	oidc-usermodel-realm-role-mapper	\N	871d7428-9633-4d5e-9eb2-fc6bf327f482
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	client roles	openid-connect	oidc-usermodel-client-role-mapper	\N	871d7428-9633-4d5e-9eb2-fc6bf327f482
91a21789-017c-4e1b-b2fb-7549e5491d6c	audience resolve	openid-connect	oidc-audience-resolve-mapper	\N	871d7428-9633-4d5e-9eb2-fc6bf327f482
1a2c16d6-a0c5-4bf2-a0a3-5266477c2721	allowed web origins	openid-connect	oidc-allowed-origins-mapper	\N	c8537f7f-9331-4e3b-b00a-5ddd99090e4a
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	upn	openid-connect	oidc-usermodel-property-mapper	\N	cee7c969-b9b9-4950-b20c-4a9e8a8abf35
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	groups	openid-connect	oidc-usermodel-realm-role-mapper	\N	cee7c969-b9b9-4950-b20c-4a9e8a8abf35
84f5d33d-0dcc-42e3-9ef9-b5a0dab91a67	acr loa level	openid-connect	oidc-acr-mapper	\N	680c65ca-f619-4a7b-8f5b-8c0305a67977
efc5c9fd-ef24-4072-ae12-1b4f3db58424	locale	openid-connect	oidc-usermodel-attribute-mapper	da1ad2c2-5f89-4a05-80b1-4150cbbffeec	\N
e3565b0c-9341-4803-bf27-de3a7f83daa3	Client ID	openid-connect	oidc-usersessionmodel-note-mapper	3b4c345b-bc78-41d3-b010-de6e5eef0a67	\N
151fcf5f-3410-46b5-bbe5-189d41627ecf	Client Host	openid-connect	oidc-usersessionmodel-note-mapper	3b4c345b-bc78-41d3-b010-de6e5eef0a67	\N
42ab334e-0890-417c-8a95-883ec1dc200e	Client IP Address	openid-connect	oidc-usersessionmodel-note-mapper	3b4c345b-bc78-41d3-b010-de6e5eef0a67	\N
\.


--
-- TOC entry 4197 (class 0 OID 17336)
-- Dependencies: 266
-- Data for Name: protocol_mapper_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.protocol_mapper_config (protocol_mapper_id, value, name) FROM stdin;
2f182891-0d3e-416b-8838-12b46e60762c	true	userinfo.token.claim
2f182891-0d3e-416b-8838-12b46e60762c	locale	user.attribute
2f182891-0d3e-416b-8838-12b46e60762c	true	id.token.claim
2f182891-0d3e-416b-8838-12b46e60762c	true	access.token.claim
2f182891-0d3e-416b-8838-12b46e60762c	locale	claim.name
2f182891-0d3e-416b-8838-12b46e60762c	String	jsonType.label
89c4e0ec-abf5-40d7-99da-b036bb387a1b	false	single
89c4e0ec-abf5-40d7-99da-b036bb387a1b	Basic	attribute.nameformat
89c4e0ec-abf5-40d7-99da-b036bb387a1b	Role	attribute.name
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	true	userinfo.token.claim
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	profile	user.attribute
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	true	id.token.claim
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	true	access.token.claim
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	profile	claim.name
0ef5fcbc-c939-41b7-88b9-7d526ceae8ad	String	jsonType.label
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	true	userinfo.token.claim
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	locale	user.attribute
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	true	id.token.claim
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	true	access.token.claim
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	locale	claim.name
0fc019c4-6d70-4e1b-aaa3-16f6a1ae40e8	String	jsonType.label
34640bba-c836-4d6e-a436-b695fd1c948a	true	userinfo.token.claim
34640bba-c836-4d6e-a436-b695fd1c948a	gender	user.attribute
34640bba-c836-4d6e-a436-b695fd1c948a	true	id.token.claim
34640bba-c836-4d6e-a436-b695fd1c948a	true	access.token.claim
34640bba-c836-4d6e-a436-b695fd1c948a	gender	claim.name
34640bba-c836-4d6e-a436-b695fd1c948a	String	jsonType.label
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	true	userinfo.token.claim
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	picture	user.attribute
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	true	id.token.claim
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	true	access.token.claim
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	picture	claim.name
3eb73dc1-1f41-4b47-9a7e-01ba48d67496	String	jsonType.label
4bce379c-3335-444a-9e04-249ece432149	true	userinfo.token.claim
4bce379c-3335-444a-9e04-249ece432149	updatedAt	user.attribute
4bce379c-3335-444a-9e04-249ece432149	true	id.token.claim
4bce379c-3335-444a-9e04-249ece432149	true	access.token.claim
4bce379c-3335-444a-9e04-249ece432149	updated_at	claim.name
4bce379c-3335-444a-9e04-249ece432149	long	jsonType.label
583f714a-822b-4bf2-8c2c-b07eac8a83f0	true	userinfo.token.claim
583f714a-822b-4bf2-8c2c-b07eac8a83f0	birthdate	user.attribute
583f714a-822b-4bf2-8c2c-b07eac8a83f0	true	id.token.claim
583f714a-822b-4bf2-8c2c-b07eac8a83f0	true	access.token.claim
583f714a-822b-4bf2-8c2c-b07eac8a83f0	birthdate	claim.name
583f714a-822b-4bf2-8c2c-b07eac8a83f0	String	jsonType.label
5fcfc14c-f2ba-4db9-925b-c45a2b3d272e	true	userinfo.token.claim
5fcfc14c-f2ba-4db9-925b-c45a2b3d272e	true	id.token.claim
5fcfc14c-f2ba-4db9-925b-c45a2b3d272e	true	access.token.claim
927062fb-eb54-4053-a5d2-d80747f0c4e5	true	userinfo.token.claim
927062fb-eb54-4053-a5d2-d80747f0c4e5	username	user.attribute
927062fb-eb54-4053-a5d2-d80747f0c4e5	true	id.token.claim
927062fb-eb54-4053-a5d2-d80747f0c4e5	true	access.token.claim
927062fb-eb54-4053-a5d2-d80747f0c4e5	preferred_username	claim.name
927062fb-eb54-4053-a5d2-d80747f0c4e5	String	jsonType.label
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	true	userinfo.token.claim
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	nickname	user.attribute
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	true	id.token.claim
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	true	access.token.claim
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	nickname	claim.name
c4eca3bd-bec1-4001-9fbc-7c8ac22000fa	String	jsonType.label
d35ab3ac-50fd-4f21-9964-e4894c83f301	true	userinfo.token.claim
d35ab3ac-50fd-4f21-9964-e4894c83f301	middleName	user.attribute
d35ab3ac-50fd-4f21-9964-e4894c83f301	true	id.token.claim
d35ab3ac-50fd-4f21-9964-e4894c83f301	true	access.token.claim
d35ab3ac-50fd-4f21-9964-e4894c83f301	middle_name	claim.name
d35ab3ac-50fd-4f21-9964-e4894c83f301	String	jsonType.label
d4bd9808-f191-401b-aed4-e725676a62f1	true	userinfo.token.claim
d4bd9808-f191-401b-aed4-e725676a62f1	zoneinfo	user.attribute
d4bd9808-f191-401b-aed4-e725676a62f1	true	id.token.claim
d4bd9808-f191-401b-aed4-e725676a62f1	true	access.token.claim
d4bd9808-f191-401b-aed4-e725676a62f1	zoneinfo	claim.name
d4bd9808-f191-401b-aed4-e725676a62f1	String	jsonType.label
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	true	userinfo.token.claim
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	lastName	user.attribute
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	true	id.token.claim
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	true	access.token.claim
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	family_name	claim.name
e7c7c7c2-efac-4d24-84c5-e5db7cdf1922	String	jsonType.label
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	true	userinfo.token.claim
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	firstName	user.attribute
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	true	id.token.claim
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	true	access.token.claim
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	given_name	claim.name
e9dad4e4-e382-4a6b-ad89-6ae1692f8e10	String	jsonType.label
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	true	userinfo.token.claim
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	website	user.attribute
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	true	id.token.claim
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	true	access.token.claim
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	website	claim.name
eb09588d-4e6d-4bc0-a2b3-7981fdf78eeb	String	jsonType.label
bce81b0c-533b-49ee-a274-636a7a0bf7a8	true	userinfo.token.claim
bce81b0c-533b-49ee-a274-636a7a0bf7a8	emailVerified	user.attribute
bce81b0c-533b-49ee-a274-636a7a0bf7a8	true	id.token.claim
bce81b0c-533b-49ee-a274-636a7a0bf7a8	true	access.token.claim
bce81b0c-533b-49ee-a274-636a7a0bf7a8	email_verified	claim.name
bce81b0c-533b-49ee-a274-636a7a0bf7a8	boolean	jsonType.label
f84bd653-ca05-42ac-aea5-d49800bac1c8	true	userinfo.token.claim
f84bd653-ca05-42ac-aea5-d49800bac1c8	email	user.attribute
f84bd653-ca05-42ac-aea5-d49800bac1c8	true	id.token.claim
f84bd653-ca05-42ac-aea5-d49800bac1c8	true	access.token.claim
f84bd653-ca05-42ac-aea5-d49800bac1c8	email	claim.name
f84bd653-ca05-42ac-aea5-d49800bac1c8	String	jsonType.label
603fa51e-cff9-4120-ba2c-a7327f62f43d	formatted	user.attribute.formatted
603fa51e-cff9-4120-ba2c-a7327f62f43d	country	user.attribute.country
603fa51e-cff9-4120-ba2c-a7327f62f43d	postal_code	user.attribute.postal_code
603fa51e-cff9-4120-ba2c-a7327f62f43d	true	userinfo.token.claim
603fa51e-cff9-4120-ba2c-a7327f62f43d	street	user.attribute.street
603fa51e-cff9-4120-ba2c-a7327f62f43d	true	id.token.claim
603fa51e-cff9-4120-ba2c-a7327f62f43d	region	user.attribute.region
603fa51e-cff9-4120-ba2c-a7327f62f43d	true	access.token.claim
603fa51e-cff9-4120-ba2c-a7327f62f43d	locality	user.attribute.locality
7e287433-abd5-4c7e-9080-b58d196c9c58	true	userinfo.token.claim
7e287433-abd5-4c7e-9080-b58d196c9c58	phoneNumberVerified	user.attribute
7e287433-abd5-4c7e-9080-b58d196c9c58	true	id.token.claim
7e287433-abd5-4c7e-9080-b58d196c9c58	true	access.token.claim
7e287433-abd5-4c7e-9080-b58d196c9c58	phone_number_verified	claim.name
7e287433-abd5-4c7e-9080-b58d196c9c58	boolean	jsonType.label
90245ff9-20c4-423c-890a-8abd36b2d169	true	userinfo.token.claim
90245ff9-20c4-423c-890a-8abd36b2d169	phoneNumber	user.attribute
90245ff9-20c4-423c-890a-8abd36b2d169	true	id.token.claim
90245ff9-20c4-423c-890a-8abd36b2d169	true	access.token.claim
90245ff9-20c4-423c-890a-8abd36b2d169	phone_number	claim.name
90245ff9-20c4-423c-890a-8abd36b2d169	String	jsonType.label
066dff1b-b506-4189-bbbb-ef3236fadf70	true	multivalued
066dff1b-b506-4189-bbbb-ef3236fadf70	foo	user.attribute
066dff1b-b506-4189-bbbb-ef3236fadf70	true	access.token.claim
066dff1b-b506-4189-bbbb-ef3236fadf70	resource_access.${client_id}.roles	claim.name
066dff1b-b506-4189-bbbb-ef3236fadf70	String	jsonType.label
62802262-f17e-4950-acf3-efe06b5886f0	true	multivalued
62802262-f17e-4950-acf3-efe06b5886f0	foo	user.attribute
62802262-f17e-4950-acf3-efe06b5886f0	true	access.token.claim
62802262-f17e-4950-acf3-efe06b5886f0	realm_access.roles	claim.name
62802262-f17e-4950-acf3-efe06b5886f0	String	jsonType.label
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	true	userinfo.token.claim
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	username	user.attribute
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	true	id.token.claim
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	true	access.token.claim
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	upn	claim.name
cd7976c6-a41e-4a9b-864a-9aadc3ef0143	String	jsonType.label
f1bebd80-eb96-4e06-aab4-2f270146f984	true	multivalued
f1bebd80-eb96-4e06-aab4-2f270146f984	foo	user.attribute
f1bebd80-eb96-4e06-aab4-2f270146f984	true	id.token.claim
f1bebd80-eb96-4e06-aab4-2f270146f984	true	access.token.claim
f1bebd80-eb96-4e06-aab4-2f270146f984	groups	claim.name
f1bebd80-eb96-4e06-aab4-2f270146f984	String	jsonType.label
3d08a25f-52f0-49f0-a6ff-c259a62c1c1c	true	id.token.claim
3d08a25f-52f0-49f0-a6ff-c259a62c1c1c	true	access.token.claim
efae20d5-bca9-4ac3-89fc-1436732ff18d	false	single
efae20d5-bca9-4ac3-89fc-1436732ff18d	Basic	attribute.nameformat
efae20d5-bca9-4ac3-89fc-1436732ff18d	Role	attribute.name
0563678d-3cbd-4ffa-8985-2cb26533b48d	true	userinfo.token.claim
0563678d-3cbd-4ffa-8985-2cb26533b48d	locale	user.attribute
0563678d-3cbd-4ffa-8985-2cb26533b48d	true	id.token.claim
0563678d-3cbd-4ffa-8985-2cb26533b48d	true	access.token.claim
0563678d-3cbd-4ffa-8985-2cb26533b48d	locale	claim.name
0563678d-3cbd-4ffa-8985-2cb26533b48d	String	jsonType.label
0ac57a9b-7838-40e0-8fed-a5882dc0c256	true	userinfo.token.claim
0ac57a9b-7838-40e0-8fed-a5882dc0c256	firstName	user.attribute
0ac57a9b-7838-40e0-8fed-a5882dc0c256	true	id.token.claim
0ac57a9b-7838-40e0-8fed-a5882dc0c256	true	access.token.claim
0ac57a9b-7838-40e0-8fed-a5882dc0c256	given_name	claim.name
0ac57a9b-7838-40e0-8fed-a5882dc0c256	String	jsonType.label
26d4cc39-4e04-4189-8128-be9e3d203af8	true	userinfo.token.claim
26d4cc39-4e04-4189-8128-be9e3d203af8	true	id.token.claim
26d4cc39-4e04-4189-8128-be9e3d203af8	true	access.token.claim
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	true	userinfo.token.claim
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	picture	user.attribute
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	true	id.token.claim
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	true	access.token.claim
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	picture	claim.name
58a5fa8d-ae83-4fd7-9c01-b6dcf5305aa7	String	jsonType.label
6f1e123d-5d83-4f10-a34a-294f9aec4087	true	userinfo.token.claim
6f1e123d-5d83-4f10-a34a-294f9aec4087	gender	user.attribute
6f1e123d-5d83-4f10-a34a-294f9aec4087	true	id.token.claim
6f1e123d-5d83-4f10-a34a-294f9aec4087	true	access.token.claim
6f1e123d-5d83-4f10-a34a-294f9aec4087	gender	claim.name
6f1e123d-5d83-4f10-a34a-294f9aec4087	String	jsonType.label
83f4b20d-4bb9-45fa-a70a-1fee7226194b	true	userinfo.token.claim
83f4b20d-4bb9-45fa-a70a-1fee7226194b	website	user.attribute
83f4b20d-4bb9-45fa-a70a-1fee7226194b	true	id.token.claim
83f4b20d-4bb9-45fa-a70a-1fee7226194b	true	access.token.claim
83f4b20d-4bb9-45fa-a70a-1fee7226194b	website	claim.name
83f4b20d-4bb9-45fa-a70a-1fee7226194b	String	jsonType.label
8ed89070-4a74-4fd8-ba16-add0d99c4d25	true	userinfo.token.claim
8ed89070-4a74-4fd8-ba16-add0d99c4d25	profile	user.attribute
8ed89070-4a74-4fd8-ba16-add0d99c4d25	true	id.token.claim
8ed89070-4a74-4fd8-ba16-add0d99c4d25	true	access.token.claim
8ed89070-4a74-4fd8-ba16-add0d99c4d25	profile	claim.name
8ed89070-4a74-4fd8-ba16-add0d99c4d25	String	jsonType.label
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	true	userinfo.token.claim
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	username	user.attribute
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	true	id.token.claim
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	true	access.token.claim
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	preferred_username	claim.name
ab4f4509-2e97-45c5-82a9-14c0be5a3b3f	String	jsonType.label
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	true	userinfo.token.claim
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	updatedAt	user.attribute
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	true	id.token.claim
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	true	access.token.claim
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	updated_at	claim.name
b31ed5bc-2ffd-4e8b-b780-07deab3651b9	long	jsonType.label
c8625e8c-41d3-47e3-82ea-b3f1b495a807	true	userinfo.token.claim
c8625e8c-41d3-47e3-82ea-b3f1b495a807	middleName	user.attribute
c8625e8c-41d3-47e3-82ea-b3f1b495a807	true	id.token.claim
c8625e8c-41d3-47e3-82ea-b3f1b495a807	true	access.token.claim
c8625e8c-41d3-47e3-82ea-b3f1b495a807	middle_name	claim.name
c8625e8c-41d3-47e3-82ea-b3f1b495a807	String	jsonType.label
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	true	userinfo.token.claim
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	nickname	user.attribute
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	true	id.token.claim
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	true	access.token.claim
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	nickname	claim.name
e4ddf1bc-5db3-4e56-8114-181c6ffab5e3	String	jsonType.label
ea71c774-6985-4e15-af4a-8c99fd363ad2	true	userinfo.token.claim
ea71c774-6985-4e15-af4a-8c99fd363ad2	zoneinfo	user.attribute
ea71c774-6985-4e15-af4a-8c99fd363ad2	true	id.token.claim
ea71c774-6985-4e15-af4a-8c99fd363ad2	true	access.token.claim
ea71c774-6985-4e15-af4a-8c99fd363ad2	zoneinfo	claim.name
ea71c774-6985-4e15-af4a-8c99fd363ad2	String	jsonType.label
f468576e-be36-40da-bc10-6f715e1ab37b	true	userinfo.token.claim
f468576e-be36-40da-bc10-6f715e1ab37b	birthdate	user.attribute
f468576e-be36-40da-bc10-6f715e1ab37b	true	id.token.claim
f468576e-be36-40da-bc10-6f715e1ab37b	true	access.token.claim
f468576e-be36-40da-bc10-6f715e1ab37b	birthdate	claim.name
f468576e-be36-40da-bc10-6f715e1ab37b	String	jsonType.label
fc8c7eec-0ab3-4e81-9c0f-08999028324b	true	userinfo.token.claim
fc8c7eec-0ab3-4e81-9c0f-08999028324b	lastName	user.attribute
fc8c7eec-0ab3-4e81-9c0f-08999028324b	true	id.token.claim
fc8c7eec-0ab3-4e81-9c0f-08999028324b	true	access.token.claim
fc8c7eec-0ab3-4e81-9c0f-08999028324b	family_name	claim.name
fc8c7eec-0ab3-4e81-9c0f-08999028324b	String	jsonType.label
3c721671-f565-4e61-8b24-982e41cef214	true	userinfo.token.claim
3c721671-f565-4e61-8b24-982e41cef214	emailVerified	user.attribute
3c721671-f565-4e61-8b24-982e41cef214	true	id.token.claim
3c721671-f565-4e61-8b24-982e41cef214	true	access.token.claim
3c721671-f565-4e61-8b24-982e41cef214	email_verified	claim.name
3c721671-f565-4e61-8b24-982e41cef214	boolean	jsonType.label
7692e992-b756-4fe3-abef-5e16052459e9	true	userinfo.token.claim
7692e992-b756-4fe3-abef-5e16052459e9	email	user.attribute
7692e992-b756-4fe3-abef-5e16052459e9	true	id.token.claim
7692e992-b756-4fe3-abef-5e16052459e9	true	access.token.claim
7692e992-b756-4fe3-abef-5e16052459e9	email	claim.name
7692e992-b756-4fe3-abef-5e16052459e9	String	jsonType.label
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	formatted	user.attribute.formatted
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	country	user.attribute.country
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	postal_code	user.attribute.postal_code
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	true	userinfo.token.claim
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	street	user.attribute.street
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	true	id.token.claim
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	region	user.attribute.region
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	true	access.token.claim
c3a71e5c-4832-4298-a8a1-c3d85e93c4f5	locality	user.attribute.locality
a84ab67b-7286-4689-89ed-3cf15c689f2c	true	userinfo.token.claim
a84ab67b-7286-4689-89ed-3cf15c689f2c	phoneNumberVerified	user.attribute
a84ab67b-7286-4689-89ed-3cf15c689f2c	true	id.token.claim
a84ab67b-7286-4689-89ed-3cf15c689f2c	true	access.token.claim
a84ab67b-7286-4689-89ed-3cf15c689f2c	phone_number_verified	claim.name
a84ab67b-7286-4689-89ed-3cf15c689f2c	boolean	jsonType.label
fb49ac08-0a80-4869-a661-013a0a9cb495	true	userinfo.token.claim
fb49ac08-0a80-4869-a661-013a0a9cb495	phoneNumber	user.attribute
fb49ac08-0a80-4869-a661-013a0a9cb495	true	id.token.claim
fb49ac08-0a80-4869-a661-013a0a9cb495	true	access.token.claim
fb49ac08-0a80-4869-a661-013a0a9cb495	phone_number	claim.name
fb49ac08-0a80-4869-a661-013a0a9cb495	String	jsonType.label
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	true	multivalued
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	foo	user.attribute
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	true	access.token.claim
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	resource_access.${client_id}.roles	claim.name
249cc2f4-acbf-42ec-bfb5-b62aae0d3279	String	jsonType.label
dceaeebe-da8d-4fe7-b25b-350171a61421	true	multivalued
dceaeebe-da8d-4fe7-b25b-350171a61421	foo	user.attribute
dceaeebe-da8d-4fe7-b25b-350171a61421	true	access.token.claim
dceaeebe-da8d-4fe7-b25b-350171a61421	realm_access.roles	claim.name
dceaeebe-da8d-4fe7-b25b-350171a61421	String	jsonType.label
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	true	userinfo.token.claim
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	username	user.attribute
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	true	id.token.claim
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	true	access.token.claim
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	upn	claim.name
ad3b6784-d677-4fdb-8298-4f8a5e15f62e	String	jsonType.label
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	true	multivalued
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	foo	user.attribute
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	true	id.token.claim
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	true	access.token.claim
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	groups	claim.name
ecc47dfa-2d60-462d-83a6-48c3fc7ab219	String	jsonType.label
84f5d33d-0dcc-42e3-9ef9-b5a0dab91a67	true	id.token.claim
84f5d33d-0dcc-42e3-9ef9-b5a0dab91a67	true	access.token.claim
efc5c9fd-ef24-4072-ae12-1b4f3db58424	true	userinfo.token.claim
efc5c9fd-ef24-4072-ae12-1b4f3db58424	locale	user.attribute
efc5c9fd-ef24-4072-ae12-1b4f3db58424	true	id.token.claim
efc5c9fd-ef24-4072-ae12-1b4f3db58424	true	access.token.claim
efc5c9fd-ef24-4072-ae12-1b4f3db58424	locale	claim.name
efc5c9fd-ef24-4072-ae12-1b4f3db58424	String	jsonType.label
151fcf5f-3410-46b5-bbe5-189d41627ecf	clientHost	user.session.note
151fcf5f-3410-46b5-bbe5-189d41627ecf	true	id.token.claim
151fcf5f-3410-46b5-bbe5-189d41627ecf	true	access.token.claim
151fcf5f-3410-46b5-bbe5-189d41627ecf	clientHost	claim.name
151fcf5f-3410-46b5-bbe5-189d41627ecf	String	jsonType.label
42ab334e-0890-417c-8a95-883ec1dc200e	clientAddress	user.session.note
42ab334e-0890-417c-8a95-883ec1dc200e	true	id.token.claim
42ab334e-0890-417c-8a95-883ec1dc200e	true	access.token.claim
42ab334e-0890-417c-8a95-883ec1dc200e	clientAddress	claim.name
42ab334e-0890-417c-8a95-883ec1dc200e	String	jsonType.label
e3565b0c-9341-4803-bf27-de3a7f83daa3	client_id	user.session.note
e3565b0c-9341-4803-bf27-de3a7f83daa3	true	id.token.claim
e3565b0c-9341-4803-bf27-de3a7f83daa3	true	access.token.claim
e3565b0c-9341-4803-bf27-de3a7f83daa3	client_id	claim.name
e3565b0c-9341-4803-bf27-de3a7f83daa3	String	jsonType.label
\.


--
-- TOC entry 4198 (class 0 OID 17341)
-- Dependencies: 267
-- Data for Name: realm; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm (id, access_code_lifespan, user_action_lifespan, access_token_lifespan, account_theme, admin_theme, email_theme, enabled, events_enabled, events_expiration, login_theme, name, not_before, password_policy, registration_allowed, remember_me, reset_password_allowed, social, ssl_required, sso_idle_timeout, sso_max_lifespan, update_profile_on_soc_login, verify_email, master_admin_client, login_lifespan, internationalization_enabled, default_locale, reg_email_as_username, admin_events_enabled, admin_events_details_enabled, edit_username_allowed, otp_policy_counter, otp_policy_window, otp_policy_period, otp_policy_digits, otp_policy_alg, otp_policy_type, browser_flow, registration_flow, direct_grant_flow, reset_credentials_flow, client_auth_flow, offline_session_idle_timeout, revoke_refresh_token, access_token_life_implicit, login_with_email_allowed, duplicate_emails_allowed, docker_auth_flow, refresh_token_max_reuse, allow_user_managed_access, sso_max_lifespan_remember_me, sso_idle_timeout_remember_me, default_role) FROM stdin;
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	60	300	60	\N	\N	\N	t	f	0	\N	master	0	\N	f	f	f	f	EXTERNAL	1800	36000	f	f	a3527544-6fee-43dc-ada4-6a837c417f79	1800	f	\N	f	f	f	f	0	1	30	6	HmacSHA1	totp	88e49255-c6e1-4fbd-b2fe-75fb6b9493c4	d6b77025-4e99-400c-88cc-9ac1ace26032	df783192-1bf0-4053-ba02-fbf607c91cf2	d6ee51d2-f6cb-43c6-912d-fdf4e35728e2	e6a75012-3219-47f5-b340-1a1119628fd7	2592000	f	900	t	f	00fbe4c5-dcf3-4bbc-85ac-03eb300b1246	0	f	0	0	9aaf53d1-0505-46c4-bd28-caf90f942e26
91b6368f-f02a-4e5b-8d27-20da1c2372ce	86400	300	432000	\N	\N	\N	t	f	0	\N	ewallet	0	\N	f	f	f	f	EXTERNAL	1800	36000	f	f	ae5a42c5-047b-45ce-a7c8-08be461cb061	1800	f	\N	f	f	f	f	0	1	30	6	HmacSHA1	totp	1c68fc69-574b-4e89-b04b-d9fb9277696b	47922ad7-02a6-4f44-ab46-ddd537b9fa95	8b9f414a-a1cc-4c77-a79b-b57412276ef7	0142b7d1-5a1a-4327-84fe-f44313bef021	22a40943-29eb-4936-baf5-cd00dbcce733	2592000	f	900	t	f	fe522331-6900-4f8f-abbb-866902f71fd3	0	f	0	0	d8c5e45d-a096-4e15-928d-c1ac4f013147
\.


--
-- TOC entry 4199 (class 0 OID 17374)
-- Dependencies: 268
-- Data for Name: realm_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_attribute (name, realm_id, value) FROM stdin;
_browser_header.contentSecurityPolicyReportOnly	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	
_browser_header.xContentTypeOptions	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	nosniff
_browser_header.xRobotsTag	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	none
_browser_header.xFrameOptions	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	SAMEORIGIN
_browser_header.contentSecurityPolicy	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	frame-src 'self'; frame-ancestors 'self'; object-src 'none';
_browser_header.xXSSProtection	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1; mode=block
_browser_header.strictTransportSecurity	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	max-age=31536000; includeSubDomains
bruteForceProtected	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	false
permanentLockout	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	false
maxFailureWaitSeconds	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	900
minimumQuickLoginWaitSeconds	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	60
waitIncrementSeconds	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	60
quickLoginCheckMilliSeconds	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	1000
maxDeltaTimeSeconds	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	43200
failureFactor	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	30
realmReusableOtpCode	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	false
displayName	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	Keycloak
displayNameHtml	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	<div class="kc-logo-text"><span>Keycloak</span></div>
defaultSignatureAlgorithm	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	RS256
offlineSessionMaxLifespanEnabled	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	false
offlineSessionMaxLifespan	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	5184000
shortVerificationUri	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
actionTokenGeneratedByUserLifespan-verify-email	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
actionTokenGeneratedByUserLifespan-idp-verify-account-via-email	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
actionTokenGeneratedByUserLifespan-reset-credentials	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
actionTokenGeneratedByUserLifespan-execute-actions	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
bruteForceProtected	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
permanentLockout	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
maxFailureWaitSeconds	91b6368f-f02a-4e5b-8d27-20da1c2372ce	900
minimumQuickLoginWaitSeconds	91b6368f-f02a-4e5b-8d27-20da1c2372ce	60
waitIncrementSeconds	91b6368f-f02a-4e5b-8d27-20da1c2372ce	60
quickLoginCheckMilliSeconds	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1000
maxDeltaTimeSeconds	91b6368f-f02a-4e5b-8d27-20da1c2372ce	43200
failureFactor	91b6368f-f02a-4e5b-8d27-20da1c2372ce	30
actionTokenGeneratedByAdminLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	43200
actionTokenGeneratedByUserLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	300
defaultSignatureAlgorithm	91b6368f-f02a-4e5b-8d27-20da1c2372ce	RS256
oauth2DeviceCodeLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	600
oauth2DevicePollingInterval	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5
offlineSessionMaxLifespanEnabled	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
offlineSessionMaxLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5184000
clientSessionIdleTimeout	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
clientSessionMaxLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
clientOfflineSessionIdleTimeout	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
clientOfflineSessionMaxLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
realmReusableOtpCode	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
webAuthnPolicyRpEntityName	91b6368f-f02a-4e5b-8d27-20da1c2372ce	keycloak
webAuthnPolicySignatureAlgorithms	91b6368f-f02a-4e5b-8d27-20da1c2372ce	ES256
webAuthnPolicyRpId	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
webAuthnPolicyAttestationConveyancePreference	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyAuthenticatorAttachment	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyRequireResidentKey	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyUserVerificationRequirement	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyCreateTimeout	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
webAuthnPolicyAvoidSameAuthenticatorRegister	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
webAuthnPolicyRpEntityNamePasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	keycloak
webAuthnPolicySignatureAlgorithmsPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	ES256
webAuthnPolicyRpIdPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
webAuthnPolicyAttestationConveyancePreferencePasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyAuthenticatorAttachmentPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyRequireResidentKeyPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyUserVerificationRequirementPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	not specified
webAuthnPolicyCreateTimeoutPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	0
webAuthnPolicyAvoidSameAuthenticatorRegisterPasswordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	false
client-policies.profiles	91b6368f-f02a-4e5b-8d27-20da1c2372ce	{"profiles":[]}
client-policies.policies	91b6368f-f02a-4e5b-8d27-20da1c2372ce	{"policies":[]}
cibaAuthRequestedUserHint	91b6368f-f02a-4e5b-8d27-20da1c2372ce	login_hint
cibaBackchannelTokenDeliveryMode	91b6368f-f02a-4e5b-8d27-20da1c2372ce	poll
cibaExpiresIn	91b6368f-f02a-4e5b-8d27-20da1c2372ce	120
cibaInterval	91b6368f-f02a-4e5b-8d27-20da1c2372ce	5
parRequestUriLifespan	91b6368f-f02a-4e5b-8d27-20da1c2372ce	60
_browser_header.contentSecurityPolicyReportOnly	91b6368f-f02a-4e5b-8d27-20da1c2372ce	
_browser_header.xContentTypeOptions	91b6368f-f02a-4e5b-8d27-20da1c2372ce	nosniff
_browser_header.xRobotsTag	91b6368f-f02a-4e5b-8d27-20da1c2372ce	none
_browser_header.xFrameOptions	91b6368f-f02a-4e5b-8d27-20da1c2372ce	SAMEORIGIN
_browser_header.contentSecurityPolicy	91b6368f-f02a-4e5b-8d27-20da1c2372ce	frame-src 'self'; frame-ancestors 'self'; object-src 'none';
_browser_header.xXSSProtection	91b6368f-f02a-4e5b-8d27-20da1c2372ce	1; mode=block
_browser_header.strictTransportSecurity	91b6368f-f02a-4e5b-8d27-20da1c2372ce	max-age=31536000; includeSubDomains
\.


--
-- TOC entry 4200 (class 0 OID 17379)
-- Dependencies: 269
-- Data for Name: realm_default_groups; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_default_groups (realm_id, group_id) FROM stdin;
\.


--
-- TOC entry 4201 (class 0 OID 17382)
-- Dependencies: 270
-- Data for Name: realm_enabled_event_types; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_enabled_event_types (realm_id, value) FROM stdin;
\.


--
-- TOC entry 4202 (class 0 OID 17385)
-- Dependencies: 271
-- Data for Name: realm_events_listeners; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_events_listeners (realm_id, value) FROM stdin;
95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	jboss-logging
91b6368f-f02a-4e5b-8d27-20da1c2372ce	jboss-logging
\.


--
-- TOC entry 4203 (class 0 OID 17388)
-- Dependencies: 272
-- Data for Name: realm_localizations; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_localizations (realm_id, locale, texts) FROM stdin;
\.


--
-- TOC entry 4204 (class 0 OID 17393)
-- Dependencies: 273
-- Data for Name: realm_required_credential; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_required_credential (type, form_label, input, secret, realm_id) FROM stdin;
password	password	t	t	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42
password	password	t	t	91b6368f-f02a-4e5b-8d27-20da1c2372ce
\.


--
-- TOC entry 4205 (class 0 OID 17400)
-- Dependencies: 274
-- Data for Name: realm_smtp_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_smtp_config (realm_id, value, name) FROM stdin;
\.


--
-- TOC entry 4206 (class 0 OID 17405)
-- Dependencies: 275
-- Data for Name: realm_supported_locales; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.realm_supported_locales (realm_id, value) FROM stdin;
\.


--
-- TOC entry 4207 (class 0 OID 17408)
-- Dependencies: 276
-- Data for Name: redirect_uris; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.redirect_uris (client_id, value) FROM stdin;
fbf96de2-0cba-41c0-a16e-a72847b30ec7	/realms/master/account/*
2df1bef9-57cf-4b20-8103-f80c0fced836	/realms/master/account/*
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	/admin/master/console/*
5c160694-36da-4b50-b5d4-40a850a0742e	/realms/ewallet/account/*
4801f7db-6f2d-405c-9bf8-2690514d6546	/realms/ewallet/account/*
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	/admin/ewallet/console/*
3b4c345b-bc78-41d3-b010-de6e5eef0a67	/*
\.


--
-- TOC entry 4208 (class 0 OID 17411)
-- Dependencies: 277
-- Data for Name: required_action_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.required_action_config (required_action_id, value, name) FROM stdin;
\.


--
-- TOC entry 4209 (class 0 OID 17416)
-- Dependencies: 278
-- Data for Name: required_action_provider; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.required_action_provider (id, alias, name, realm_id, enabled, default_action, provider_id, priority) FROM stdin;
d624ebe4-ffe1-4ce3-8f56-2069d414c6d5	VERIFY_EMAIL	Verify Email	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	VERIFY_EMAIL	50
53079acd-043b-4438-bbcf-8e85ad3d14cb	UPDATE_PROFILE	Update Profile	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	UPDATE_PROFILE	40
945d0548-1497-4c2b-a6c5-310596cb90c6	CONFIGURE_TOTP	Configure OTP	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	CONFIGURE_TOTP	10
5ce4ed8b-6f17-4ea3-9da4-12d19ebec1f3	UPDATE_PASSWORD	Update Password	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	UPDATE_PASSWORD	30
d78bb055-b0d2-45ab-93b9-2ff87294551c	TERMS_AND_CONDITIONS	Terms and Conditions	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	f	TERMS_AND_CONDITIONS	20
65e2974c-ab68-4dd6-9734-33a14f0185ad	delete_account	Delete Account	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	f	f	delete_account	60
627135ad-0e0c-43a2-89bb-ddb8b3e533de	update_user_locale	Update User Locale	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	update_user_locale	1000
3552d1d2-ddd1-46be-9cc9-d9b0bdffce02	webauthn-register	Webauthn Register	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	webauthn-register	70
892a623a-468a-49e5-b121-285d6bf02aae	webauthn-register-passwordless	Webauthn Register Passwordless	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	t	f	webauthn-register-passwordless	80
eb8fd555-6648-4fd8-aa29-fcc3537c6abf	VERIFY_EMAIL	Verify Email	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	VERIFY_EMAIL	50
d170e6ec-d661-4e26-8083-03d22756517e	UPDATE_PROFILE	Update Profile	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	UPDATE_PROFILE	40
1f5b727e-8a2a-4744-b989-9156fad5478a	CONFIGURE_TOTP	Configure OTP	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	CONFIGURE_TOTP	10
0b88615f-13f6-4783-8c00-27e3e08d6c22	UPDATE_PASSWORD	Update Password	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	UPDATE_PASSWORD	30
e93d964d-b46a-467a-bd35-ab556fcff3f2	TERMS_AND_CONDITIONS	Terms and Conditions	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f	f	TERMS_AND_CONDITIONS	20
37ca1dab-3b49-4102-9780-7b81bdd30e73	delete_account	Delete Account	91b6368f-f02a-4e5b-8d27-20da1c2372ce	f	f	delete_account	60
4950a254-4ea7-469d-81b5-a06bf3b9fed5	update_user_locale	Update User Locale	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	update_user_locale	1000
1190121e-2c1c-4c33-a6d8-999c4aa7ae41	webauthn-register	Webauthn Register	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	webauthn-register	70
5fc44a12-5e12-42e7-96db-3d46fdc75816	webauthn-register-passwordless	Webauthn Register Passwordless	91b6368f-f02a-4e5b-8d27-20da1c2372ce	t	f	webauthn-register-passwordless	80
\.


--
-- TOC entry 4210 (class 0 OID 17423)
-- Dependencies: 279
-- Data for Name: resource_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_attribute (id, name, value, resource_id) FROM stdin;
\.


--
-- TOC entry 4211 (class 0 OID 17429)
-- Dependencies: 280
-- Data for Name: resource_policy; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_policy (resource_id, policy_id) FROM stdin;
\.


--
-- TOC entry 4212 (class 0 OID 17432)
-- Dependencies: 281
-- Data for Name: resource_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_scope (resource_id, scope_id) FROM stdin;
\.


--
-- TOC entry 4213 (class 0 OID 17435)
-- Dependencies: 282
-- Data for Name: resource_server; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_server (id, allow_rs_remote_mgmt, policy_enforce_mode, decision_strategy) FROM stdin;
\.


--
-- TOC entry 4214 (class 0 OID 17440)
-- Dependencies: 283
-- Data for Name: resource_server_perm_ticket; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_server_perm_ticket (id, owner, requester, created_timestamp, granted_timestamp, resource_id, scope_id, resource_server_id, policy_id) FROM stdin;
\.


--
-- TOC entry 4215 (class 0 OID 17445)
-- Dependencies: 284
-- Data for Name: resource_server_policy; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_server_policy (id, name, description, type, decision_strategy, logic, resource_server_id, owner) FROM stdin;
\.


--
-- TOC entry 4216 (class 0 OID 17450)
-- Dependencies: 285
-- Data for Name: resource_server_resource; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_server_resource (id, name, type, icon_uri, owner, resource_server_id, owner_managed_access, display_name) FROM stdin;
\.


--
-- TOC entry 4217 (class 0 OID 17456)
-- Dependencies: 286
-- Data for Name: resource_server_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_server_scope (id, name, icon_uri, resource_server_id, display_name) FROM stdin;
\.


--
-- TOC entry 4218 (class 0 OID 17461)
-- Dependencies: 287
-- Data for Name: resource_uris; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.resource_uris (resource_id, value) FROM stdin;
\.


--
-- TOC entry 4219 (class 0 OID 17464)
-- Dependencies: 288
-- Data for Name: role_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.role_attribute (id, role_id, name, value) FROM stdin;
\.


--
-- TOC entry 4220 (class 0 OID 17469)
-- Dependencies: 289
-- Data for Name: scope_mapping; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.scope_mapping (client_id, role_id) FROM stdin;
2df1bef9-57cf-4b20-8103-f80c0fced836	b5ae25d4-01c7-46db-aab7-a4f6bc392045
2df1bef9-57cf-4b20-8103-f80c0fced836	817a2e98-5a0b-4022-a36e-71111fa9d7be
4801f7db-6f2d-405c-9bf8-2690514d6546	ebb30c7b-0393-4ca1-9760-e7805e5a18a9
4801f7db-6f2d-405c-9bf8-2690514d6546	b23b58a3-b84c-4817-95ee-c9e253c29baf
\.


--
-- TOC entry 4221 (class 0 OID 17472)
-- Dependencies: 290
-- Data for Name: scope_policy; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.scope_policy (scope_id, policy_id) FROM stdin;
\.


--
-- TOC entry 4222 (class 0 OID 17475)
-- Dependencies: 291
-- Data for Name: user_attribute; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_attribute (name, value, user_id, id) FROM stdin;
programManagerId	uppcl	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	fa3c743d-7c69-45cc-a070-ecc007943409
mobileCountryCode	91	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	e42f97e0-15e7-4400-863d-00869b0eb074
mobileNumber	9876543210	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	31d0aa92-b212-4672-94b0-3caa4a4aa35b
twoFactorAuthCodeType	otp	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	f16ec341-345b-4da9-b5bc-9ae791b2680b
twoFactorAuthCodeDeliveryChannel	sms	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	a44a54c9-409a-439b-b50b-8adb959a5afc
programManagerId	ONDC	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	cf283507-2a96-43b0-b77b-5fa6004ea067
mobileCountryCode	91	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	9e8a65cb-6c9e-442e-95fc-57af279cf41c
mobileNumber	9876543210	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	6f0fd3a0-db20-4d10-a52b-ee68090ae0e7
twoFactorAuthCodeType	otp	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	f132fccd-3596-417d-a782-7c0047b969b0
twoFactorAuthCodeDeliveryChannel	sms	0c290e32-2580-4a12-9e3a-39f8a70ca0e7	85fcbc04-e944-478c-9a3d-06835de1b7a4
\.


--
-- TOC entry 4223 (class 0 OID 17481)
-- Dependencies: 292
-- Data for Name: user_consent; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_consent (id, client_id, user_id, created_date, last_updated_date, client_storage_provider, external_client_id) FROM stdin;
\.


--
-- TOC entry 4224 (class 0 OID 17486)
-- Dependencies: 293
-- Data for Name: user_consent_client_scope; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_consent_client_scope (user_consent_id, scope_id) FROM stdin;
\.


--
-- TOC entry 4225 (class 0 OID 17489)
-- Dependencies: 294
-- Data for Name: user_entity; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_entity (id, email, email_constraint, email_verified, enabled, federation_link, first_name, last_name, realm_id, username, created_timestamp, service_account_client_link, not_before) FROM stdin;
7cd564f4-89e9-4769-a14f-3f52fc12ff48	\N	a51fa7a8-3106-44c1-bb01-8a091bbe5b6b	f	t	\N	\N	\N	95c09d7b-c0a1-46c4-ac99-2f12a5d31a42	admin	1699444751486	\N	0
da528d3e-795b-4df0-9693-b7e58f47bc8e	ewalletadmin@integramicro.com	ewalletadmin@integramicro.com	f	t	\N	admin	admin	91b6368f-f02a-4e5b-8d27-20da1c2372ce	admin	1700198347754	\N	0
1ee0d8c5-42a2-49b1-acbf-24bfdc6c17b9	ashwiniv@gmail.com	ashwiniv@gmail.com	f	t	\N	ashwini	vaishnaw	91b6368f-f02a-4e5b-8d27-20da1c2372ce	8867739702	1700198478419	\N	0
4d4b43f1-5cbb-4a17-b78c-cd97a36bb300	jaishankar.s@gmail.com	jaishankar.s@gmail.com	f	t	\N	jaishankar	s	91b6368f-f02a-4e5b-8d27-20da1c2372ce	8867739701	1700198485667	\N	0
27d3b0f3-c94d-493f-9904-75c6724ec060	\N	59706c21-0e97-4263-b64f-b24473e78110	f	t	\N	\N	\N	91b6368f-f02a-4e5b-8d27-20da1c2372ce	service-account-ewallet-cli-client	1701069138279	3b4c345b-bc78-41d3-b010-de6e5eef0a67	0
46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21	support@uppcl.com	support@uppcl.com	f	t	\N	uppcl	uppcl	91b6368f-f02a-4e5b-8d27-20da1c2372ce	uppcl	1735813089860	\N	0
0c290e32-2580-4a12-9e3a-39f8a70ca0e7	support@ondc.com	support@ondc.com	f	t	\N	ondc	ondc	91b6368f-f02a-4e5b-8d27-20da1c2372ce	ondc	1738573147080	\N	0
\.


--
-- TOC entry 4226 (class 0 OID 17497)
-- Dependencies: 295
-- Data for Name: user_federation_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_federation_config (user_federation_provider_id, value, name) FROM stdin;
\.


--
-- TOC entry 4227 (class 0 OID 17502)
-- Dependencies: 296
-- Data for Name: user_federation_mapper; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_federation_mapper (id, name, federation_provider_id, federation_mapper_type, realm_id) FROM stdin;
\.


--
-- TOC entry 4228 (class 0 OID 17507)
-- Dependencies: 297
-- Data for Name: user_federation_mapper_config; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_federation_mapper_config (user_federation_mapper_id, value, name) FROM stdin;
\.


--
-- TOC entry 4229 (class 0 OID 17512)
-- Dependencies: 298
-- Data for Name: user_federation_provider; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_federation_provider (id, changed_sync_period, display_name, full_sync_period, last_sync, priority, provider_name, realm_id) FROM stdin;
\.


--
-- TOC entry 4230 (class 0 OID 17517)
-- Dependencies: 299
-- Data for Name: user_group_membership; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_group_membership (group_id, user_id) FROM stdin;
a929b580-7cf5-4047-bc11-4effccf19165	da528d3e-795b-4df0-9693-b7e58f47bc8e
49a04ef5-43df-42d2-81c1-6a37b1da4a23	1ee0d8c5-42a2-49b1-acbf-24bfdc6c17b9
49a04ef5-43df-42d2-81c1-6a37b1da4a23	4d4b43f1-5cbb-4a17-b78c-cd97a36bb300
d1df9004-c74f-4ae6-89c9-e1e8c10dc60c	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
977f7e71-68c8-4828-bb7b-1b6838848618	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
\.


--
-- TOC entry 4231 (class 0 OID 17520)
-- Dependencies: 300
-- Data for Name: user_required_action; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_required_action (user_id, required_action) FROM stdin;
\.


--
-- TOC entry 4232 (class 0 OID 17524)
-- Dependencies: 301
-- Data for Name: user_role_mapping; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_role_mapping (role_id, user_id) FROM stdin;
9aaf53d1-0505-46c4-bd28-caf90f942e26	7cd564f4-89e9-4769-a14f-3f52fc12ff48
98433947-9f4f-4b5e-ba52-054083394a41	7cd564f4-89e9-4769-a14f-3f52fc12ff48
68a2614e-7d2d-4d49-b3ab-1ddddfb7dab2	7cd564f4-89e9-4769-a14f-3f52fc12ff48
e70f9c29-e84a-4a64-bf9c-b1a6234cae2c	7cd564f4-89e9-4769-a14f-3f52fc12ff48
f7bac543-d8cc-4555-be77-9acd7b7fd908	7cd564f4-89e9-4769-a14f-3f52fc12ff48
04a8ea47-eb71-45e7-b39d-73771ff48beb	7cd564f4-89e9-4769-a14f-3f52fc12ff48
802a340a-f663-40f5-9f6a-36354b44c3a3	7cd564f4-89e9-4769-a14f-3f52fc12ff48
4a672d17-ce87-4178-baea-06bb46c3cec1	7cd564f4-89e9-4769-a14f-3f52fc12ff48
b30178a4-cf01-496a-86db-81b53152732e	7cd564f4-89e9-4769-a14f-3f52fc12ff48
835f30f7-b230-4ebc-8bc8-4f1bf0b4f11b	7cd564f4-89e9-4769-a14f-3f52fc12ff48
820b9a9b-2c71-4226-8158-31d1a7543a82	7cd564f4-89e9-4769-a14f-3f52fc12ff48
013fe034-df21-48b6-9c33-04973f5763c5	7cd564f4-89e9-4769-a14f-3f52fc12ff48
00249b89-5694-4c7b-85ef-2fc078fa61de	7cd564f4-89e9-4769-a14f-3f52fc12ff48
610de627-3313-4272-bb0c-49cfea89b250	7cd564f4-89e9-4769-a14f-3f52fc12ff48
3ce218e7-0701-45c1-9d23-3e77a576e1db	7cd564f4-89e9-4769-a14f-3f52fc12ff48
312a9626-04d5-4eed-af94-7e3d04e993f7	7cd564f4-89e9-4769-a14f-3f52fc12ff48
1776d96e-dcd4-437b-9ef2-3e74fe43c335	7cd564f4-89e9-4769-a14f-3f52fc12ff48
8192ff50-dbb1-44a5-90fd-124e7970aa93	7cd564f4-89e9-4769-a14f-3f52fc12ff48
d23a2b9f-92f8-457f-8563-87ddeb90a2b8	7cd564f4-89e9-4769-a14f-3f52fc12ff48
d8c5e45d-a096-4e15-928d-c1ac4f013147	da528d3e-795b-4df0-9693-b7e58f47bc8e
d8c5e45d-a096-4e15-928d-c1ac4f013147	1ee0d8c5-42a2-49b1-acbf-24bfdc6c17b9
d8c5e45d-a096-4e15-928d-c1ac4f013147	4d4b43f1-5cbb-4a17-b78c-cd97a36bb300
d8c5e45d-a096-4e15-928d-c1ac4f013147	27d3b0f3-c94d-493f-9904-75c6724ec060
4230889f-cffc-4490-984a-9d730bccde98	27d3b0f3-c94d-493f-9904-75c6724ec060
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	27d3b0f3-c94d-493f-9904-75c6724ec060
a49b8441-d99a-4cdc-9a22-af382d9d0ac1	27d3b0f3-c94d-493f-9904-75c6724ec060
d8c5e45d-a096-4e15-928d-c1ac4f013147	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
592ece23-9866-4e4b-9c75-b8443176c72a	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
f66d08c6-bf87-47ea-8d8d-a2d69a375aa3	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
778f87d7-602b-4db7-a2e8-94115d3bea42	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
59d52a28-65f1-4093-915f-24146e356957	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
e7ed9d4c-ea0b-4143-9ab1-92ca86cb6517	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
b23b58a3-b84c-4817-95ee-c9e253c29baf	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
df16a083-8e39-4a25-b360-f185234422ca	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
ebb30c7b-0393-4ca1-9760-e7805e5a18a9	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
6385c51a-58cd-470c-9945-fc2db57fd68e	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
0940ba28-50bf-42d5-95b7-20792af46f82	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
94193953-57fd-42da-a9eb-74f28354f93a	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
3e02b97e-052b-48f8-b9b7-9ceedd39094a	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
065622fb-0985-4c74-9916-46b3c1218e41	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
727e6380-eec2-4065-8995-5c1309cf0cac	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
5b58ae8f-48ba-453c-99f4-bf5229430c65	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
4230889f-cffc-4490-984a-9d730bccde98	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
e328bce9-2bab-43ee-b232-2cf206428589	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
42bb4424-9d6c-425f-ab0c-088d05b990f0	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
782c4764-8359-4c1c-9ace-26e0155067e2	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
a49b8441-d99a-4cdc-9a22-af382d9d0ac1	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
5986b6f8-6876-4c03-8af2-942ea7402e4e	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
9e371d9c-ffea-4b79-83d2-1c20b872a1d5	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
14f02357-36a4-4afe-a524-8c567db39451	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
67232ca4-983a-4b47-af6c-575f6142975c	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
89fbef37-0e96-49b8-9939-dd1a57a5163b	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
65420526-8bb6-4a21-a900-ed7e14f4cfaf	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
5a19c142-dcdc-4dce-99d0-dc1003430f70	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
156a14fb-261c-4bd6-95a5-7584fa85fafd	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
15e28fea-a513-42eb-9f90-d97892f6a661	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	46d44a4e-2ed9-448a-a6e9-91aa4e0f6f21
d8c5e45d-a096-4e15-928d-c1ac4f013147	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
bdd9af62-7c45-47fe-9d9d-a11af9ab5583	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
65420526-8bb6-4a21-a900-ed7e14f4cfaf	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
156a14fb-261c-4bd6-95a5-7584fa85fafd	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
42bb4424-9d6c-425f-ab0c-088d05b990f0	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
782c4764-8359-4c1c-9ace-26e0155067e2	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
4230889f-cffc-4490-984a-9d730bccde98	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
3e02b97e-052b-48f8-b9b7-9ceedd39094a	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
065622fb-0985-4c74-9916-46b3c1218e41	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
e328bce9-2bab-43ee-b232-2cf206428589	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
5b58ae8f-48ba-453c-99f4-bf5229430c65	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
6385c51a-58cd-470c-9945-fc2db57fd68e	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
0940ba28-50bf-42d5-95b7-20792af46f82	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
df16a083-8e39-4a25-b360-f185234422ca	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
ebb30c7b-0393-4ca1-9760-e7805e5a18a9	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
e7ed9d4c-ea0b-4143-9ab1-92ca86cb6517	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
a49b8441-d99a-4cdc-9a22-af382d9d0ac1	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
9e371d9c-ffea-4b79-83d2-1c20b872a1d5	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
5986b6f8-6876-4c03-8af2-942ea7402e4e	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
94193953-57fd-42da-a9eb-74f28354f93a	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
14f02357-36a4-4afe-a524-8c567db39451	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
67232ca4-983a-4b47-af6c-575f6142975c	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
5a19c142-dcdc-4dce-99d0-dc1003430f70	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
89fbef37-0e96-49b8-9939-dd1a57a5163b	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
15e28fea-a513-42eb-9f90-d97892f6a661	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
b23b58a3-b84c-4817-95ee-c9e253c29baf	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
59d52a28-65f1-4093-915f-24146e356957	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
727e6380-eec2-4065-8995-5c1309cf0cac	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
778f87d7-602b-4db7-a2e8-94115d3bea42	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
592ece23-9866-4e4b-9c75-b8443176c72a	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
f66d08c6-bf87-47ea-8d8d-a2d69a375aa3	0c290e32-2580-4a12-9e3a-39f8a70ca0e7
\.


--
-- TOC entry 4233 (class 0 OID 17527)
-- Dependencies: 302
-- Data for Name: user_session; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_session (id, auth_method, ip_address, last_session_refresh, login_username, realm_id, remember_me, started, user_id, user_session_state, broker_session_id, broker_user_id) FROM stdin;
\.


--
-- TOC entry 4234 (class 0 OID 17533)
-- Dependencies: 303
-- Data for Name: user_session_note; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.user_session_note (user_session, name, value) FROM stdin;
\.


--
-- TOC entry 4235 (class 0 OID 17538)
-- Dependencies: 304
-- Data for Name: username_login_failure; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.username_login_failure (realm_id, username, failed_login_not_before, last_failure, last_ip_failure, num_failures) FROM stdin;
\.


--
-- TOC entry 4236 (class 0 OID 17543)
-- Dependencies: 305
-- Data for Name: web_origins; Type: TABLE DATA; Schema: public; Owner: iwallet
--

COPY public.web_origins (client_id, value) FROM stdin;
090d26bc-cabc-46d3-8f83-1e27ee4f99ff	+
da1ad2c2-5f89-4a05-80b1-4150cbbffeec	+
3b4c345b-bc78-41d3-b010-de6e5eef0a67	/*
\.


--
-- TOC entry 3925 (class 2606 OID 17547)
-- Name: username_login_failure CONSTRAINT_17-2; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.username_login_failure
    ADD CONSTRAINT "CONSTRAINT_17-2" PRIMARY KEY (realm_id, username);


--
-- TOC entry 3778 (class 2606 OID 17549)
-- Name: keycloak_role UK_J3RWUVD56ONTGSUHOGM184WW2-2; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.keycloak_role
    ADD CONSTRAINT "UK_J3RWUVD56ONTGSUHOGM184WW2-2" UNIQUE (name, client_realm_constraint);


--
-- TOC entry 3664 (class 2606 OID 17551)
-- Name: client_auth_flow_bindings c_cli_flow_bind; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_auth_flow_bindings
    ADD CONSTRAINT c_cli_flow_bind PRIMARY KEY (client_id, binding_name);


--
-- TOC entry 3679 (class 2606 OID 17553)
-- Name: client_scope_client c_cli_scope_bind; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope_client
    ADD CONSTRAINT c_cli_scope_bind PRIMARY KEY (client_id, scope_id);


--
-- TOC entry 3666 (class 2606 OID 17555)
-- Name: client_initial_access cnstr_client_init_acc_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_initial_access
    ADD CONSTRAINT cnstr_client_init_acc_pk PRIMARY KEY (id);


--
-- TOC entry 3813 (class 2606 OID 17557)
-- Name: realm_default_groups con_group_id_def_groups; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_default_groups
    ADD CONSTRAINT con_group_id_def_groups UNIQUE (group_id);


--
-- TOC entry 3655 (class 2606 OID 17559)
-- Name: broker_link constr_broker_link_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.broker_link
    ADD CONSTRAINT constr_broker_link_pk PRIMARY KEY (identity_provider, user_id);


--
-- TOC entry 3698 (class 2606 OID 17561)
-- Name: client_user_session_note constr_cl_usr_ses_note; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_user_session_note
    ADD CONSTRAINT constr_cl_usr_ses_note PRIMARY KEY (client_session, name);


--
-- TOC entry 3704 (class 2606 OID 17563)
-- Name: component_config constr_component_config_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.component_config
    ADD CONSTRAINT constr_component_config_pk PRIMARY KEY (id);


--
-- TOC entry 3700 (class 2606 OID 17565)
-- Name: component constr_component_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.component
    ADD CONSTRAINT constr_component_pk PRIMARY KEY (id);


--
-- TOC entry 3741 (class 2606 OID 17567)
-- Name: fed_user_required_action constr_fed_required_action; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_required_action
    ADD CONSTRAINT constr_fed_required_action PRIMARY KEY (required_action, user_id);


--
-- TOC entry 3723 (class 2606 OID 17569)
-- Name: fed_user_attribute constr_fed_user_attr_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_attribute
    ADD CONSTRAINT constr_fed_user_attr_pk PRIMARY KEY (id);


--
-- TOC entry 3726 (class 2606 OID 17571)
-- Name: fed_user_consent constr_fed_user_consent_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_consent
    ADD CONSTRAINT constr_fed_user_consent_pk PRIMARY KEY (id);


--
-- TOC entry 3733 (class 2606 OID 17573)
-- Name: fed_user_credential constr_fed_user_cred_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_credential
    ADD CONSTRAINT constr_fed_user_cred_pk PRIMARY KEY (id);


--
-- TOC entry 3737 (class 2606 OID 17575)
-- Name: fed_user_group_membership constr_fed_user_group; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_group_membership
    ADD CONSTRAINT constr_fed_user_group PRIMARY KEY (group_id, user_id);


--
-- TOC entry 3745 (class 2606 OID 17577)
-- Name: fed_user_role_mapping constr_fed_user_role; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_role_mapping
    ADD CONSTRAINT constr_fed_user_role PRIMARY KEY (role_id, user_id);


--
-- TOC entry 3753 (class 2606 OID 17579)
-- Name: federated_user constr_federated_user; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.federated_user
    ADD CONSTRAINT constr_federated_user PRIMARY KEY (id);


--
-- TOC entry 3815 (class 2606 OID 17581)
-- Name: realm_default_groups constr_realm_default_groups; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_default_groups
    ADD CONSTRAINT constr_realm_default_groups PRIMARY KEY (realm_id, group_id);


--
-- TOC entry 3818 (class 2606 OID 17583)
-- Name: realm_enabled_event_types constr_realm_enabl_event_types; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_enabled_event_types
    ADD CONSTRAINT constr_realm_enabl_event_types PRIMARY KEY (realm_id, value);


--
-- TOC entry 3821 (class 2606 OID 17585)
-- Name: realm_events_listeners constr_realm_events_listeners; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_events_listeners
    ADD CONSTRAINT constr_realm_events_listeners PRIMARY KEY (realm_id, value);


--
-- TOC entry 3830 (class 2606 OID 17587)
-- Name: realm_supported_locales constr_realm_supported_locales; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_supported_locales
    ADD CONSTRAINT constr_realm_supported_locales PRIMARY KEY (realm_id, value);


--
-- TOC entry 3762 (class 2606 OID 17589)
-- Name: identity_provider constraint_2b; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider
    ADD CONSTRAINT constraint_2b PRIMARY KEY (internal_id);


--
-- TOC entry 3662 (class 2606 OID 17591)
-- Name: client_attributes constraint_3c; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_attributes
    ADD CONSTRAINT constraint_3c PRIMARY KEY (client_id, name);


--
-- TOC entry 3720 (class 2606 OID 17593)
-- Name: event_entity constraint_4; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.event_entity
    ADD CONSTRAINT constraint_4 PRIMARY KEY (id);


--
-- TOC entry 3749 (class 2606 OID 17595)
-- Name: federated_identity constraint_40; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.federated_identity
    ADD CONSTRAINT constraint_40 PRIMARY KEY (identity_provider, user_id);


--
-- TOC entry 3805 (class 2606 OID 17597)
-- Name: realm constraint_4a; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm
    ADD CONSTRAINT constraint_4a PRIMARY KEY (id);


--
-- TOC entry 3696 (class 2606 OID 17599)
-- Name: client_session_role constraint_5; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_role
    ADD CONSTRAINT constraint_5 PRIMARY KEY (client_session, role_id);


--
-- TOC entry 3921 (class 2606 OID 17601)
-- Name: user_session constraint_57; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_session
    ADD CONSTRAINT constraint_57 PRIMARY KEY (id);


--
-- TOC entry 3909 (class 2606 OID 17603)
-- Name: user_federation_provider constraint_5c; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_provider
    ADD CONSTRAINT constraint_5c PRIMARY KEY (id);


--
-- TOC entry 3692 (class 2606 OID 17605)
-- Name: client_session_note constraint_5e; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_note
    ADD CONSTRAINT constraint_5e PRIMARY KEY (client_session, name);


--
-- TOC entry 3657 (class 2606 OID 17607)
-- Name: client constraint_7; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client
    ADD CONSTRAINT constraint_7 PRIMARY KEY (id);


--
-- TOC entry 3687 (class 2606 OID 17609)
-- Name: client_session constraint_8; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session
    ADD CONSTRAINT constraint_8 PRIMARY KEY (id);


--
-- TOC entry 3875 (class 2606 OID 17611)
-- Name: scope_mapping constraint_81; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.scope_mapping
    ADD CONSTRAINT constraint_81 PRIMARY KEY (client_id, role_id);


--
-- TOC entry 3669 (class 2606 OID 17613)
-- Name: client_node_registrations constraint_84; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_node_registrations
    ADD CONSTRAINT constraint_84 PRIMARY KEY (client_id, name);


--
-- TOC entry 3810 (class 2606 OID 17615)
-- Name: realm_attribute constraint_9; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_attribute
    ADD CONSTRAINT constraint_9 PRIMARY KEY (name, realm_id);


--
-- TOC entry 3826 (class 2606 OID 17617)
-- Name: realm_required_credential constraint_92; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_required_credential
    ADD CONSTRAINT constraint_92 PRIMARY KEY (realm_id, type);


--
-- TOC entry 3780 (class 2606 OID 17619)
-- Name: keycloak_role constraint_a; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.keycloak_role
    ADD CONSTRAINT constraint_a PRIMARY KEY (id);


--
-- TOC entry 3637 (class 2606 OID 17621)
-- Name: admin_event_entity constraint_admin_event_entity; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.admin_event_entity
    ADD CONSTRAINT constraint_admin_event_entity PRIMARY KEY (id);


--
-- TOC entry 3653 (class 2606 OID 17623)
-- Name: authenticator_config_entry constraint_auth_cfg_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authenticator_config_entry
    ADD CONSTRAINT constraint_auth_cfg_pk PRIMARY KEY (authenticator_id, name);


--
-- TOC entry 3643 (class 2606 OID 17625)
-- Name: authentication_execution constraint_auth_exec_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authentication_execution
    ADD CONSTRAINT constraint_auth_exec_pk PRIMARY KEY (id);


--
-- TOC entry 3647 (class 2606 OID 17627)
-- Name: authentication_flow constraint_auth_flow_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authentication_flow
    ADD CONSTRAINT constraint_auth_flow_pk PRIMARY KEY (id);


--
-- TOC entry 3650 (class 2606 OID 17629)
-- Name: authenticator_config constraint_auth_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authenticator_config
    ADD CONSTRAINT constraint_auth_pk PRIMARY KEY (id);


--
-- TOC entry 3690 (class 2606 OID 17631)
-- Name: client_session_auth_status constraint_auth_status_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_auth_status
    ADD CONSTRAINT constraint_auth_status_pk PRIMARY KEY (client_session, authenticator);


--
-- TOC entry 3918 (class 2606 OID 17633)
-- Name: user_role_mapping constraint_c; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_role_mapping
    ADD CONSTRAINT constraint_c PRIMARY KEY (role_id, user_id);


--
-- TOC entry 3707 (class 2606 OID 17635)
-- Name: composite_role constraint_composite_role; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.composite_role
    ADD CONSTRAINT constraint_composite_role PRIMARY KEY (composite, child_role);


--
-- TOC entry 3694 (class 2606 OID 17637)
-- Name: client_session_prot_mapper constraint_cs_pmp_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_prot_mapper
    ADD CONSTRAINT constraint_cs_pmp_pk PRIMARY KEY (client_session, protocol_mapper_id);


--
-- TOC entry 3767 (class 2606 OID 17639)
-- Name: identity_provider_config constraint_d; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider_config
    ADD CONSTRAINT constraint_d PRIMARY KEY (identity_provider_id, name);


--
-- TOC entry 3797 (class 2606 OID 17641)
-- Name: policy_config constraint_dpc; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.policy_config
    ADD CONSTRAINT constraint_dpc PRIMARY KEY (policy_id, name);


--
-- TOC entry 3828 (class 2606 OID 17643)
-- Name: realm_smtp_config constraint_e; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_smtp_config
    ADD CONSTRAINT constraint_e PRIMARY KEY (realm_id, name);


--
-- TOC entry 3711 (class 2606 OID 17645)
-- Name: credential constraint_f; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.credential
    ADD CONSTRAINT constraint_f PRIMARY KEY (id);


--
-- TOC entry 3901 (class 2606 OID 17647)
-- Name: user_federation_config constraint_f9; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_config
    ADD CONSTRAINT constraint_f9 PRIMARY KEY (user_federation_provider_id, name);


--
-- TOC entry 3851 (class 2606 OID 17649)
-- Name: resource_server_perm_ticket constraint_fapmt; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT constraint_fapmt PRIMARY KEY (id);


--
-- TOC entry 3860 (class 2606 OID 17651)
-- Name: resource_server_resource constraint_farsr; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_resource
    ADD CONSTRAINT constraint_farsr PRIMARY KEY (id);


--
-- TOC entry 3855 (class 2606 OID 17653)
-- Name: resource_server_policy constraint_farsrp; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_policy
    ADD CONSTRAINT constraint_farsrp PRIMARY KEY (id);


--
-- TOC entry 3640 (class 2606 OID 17655)
-- Name: associated_policy constraint_farsrpap; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.associated_policy
    ADD CONSTRAINT constraint_farsrpap PRIMARY KEY (policy_id, associated_policy_id);


--
-- TOC entry 3843 (class 2606 OID 17657)
-- Name: resource_policy constraint_farsrpp; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_policy
    ADD CONSTRAINT constraint_farsrpp PRIMARY KEY (resource_id, policy_id);


--
-- TOC entry 3865 (class 2606 OID 17659)
-- Name: resource_server_scope constraint_farsrs; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_scope
    ADD CONSTRAINT constraint_farsrs PRIMARY KEY (id);


--
-- TOC entry 3846 (class 2606 OID 17661)
-- Name: resource_scope constraint_farsrsp; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_scope
    ADD CONSTRAINT constraint_farsrsp PRIMARY KEY (resource_id, scope_id);


--
-- TOC entry 3878 (class 2606 OID 17663)
-- Name: scope_policy constraint_farsrsps; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.scope_policy
    ADD CONSTRAINT constraint_farsrsps PRIMARY KEY (scope_id, policy_id);


--
-- TOC entry 3893 (class 2606 OID 17665)
-- Name: user_entity constraint_fb; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_entity
    ADD CONSTRAINT constraint_fb PRIMARY KEY (id);


--
-- TOC entry 3907 (class 2606 OID 17667)
-- Name: user_federation_mapper_config constraint_fedmapper_cfg_pm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_mapper_config
    ADD CONSTRAINT constraint_fedmapper_cfg_pm PRIMARY KEY (user_federation_mapper_id, name);


--
-- TOC entry 3903 (class 2606 OID 17669)
-- Name: user_federation_mapper constraint_fedmapperpm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_mapper
    ADD CONSTRAINT constraint_fedmapperpm PRIMARY KEY (id);


--
-- TOC entry 3731 (class 2606 OID 17671)
-- Name: fed_user_consent_cl_scope constraint_fgrntcsnt_clsc_pm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.fed_user_consent_cl_scope
    ADD CONSTRAINT constraint_fgrntcsnt_clsc_pm PRIMARY KEY (user_consent_id, scope_id);


--
-- TOC entry 3890 (class 2606 OID 17673)
-- Name: user_consent_client_scope constraint_grntcsnt_clsc_pm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_consent_client_scope
    ADD CONSTRAINT constraint_grntcsnt_clsc_pm PRIMARY KEY (user_consent_id, scope_id);


--
-- TOC entry 3885 (class 2606 OID 17675)
-- Name: user_consent constraint_grntcsnt_pm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_consent
    ADD CONSTRAINT constraint_grntcsnt_pm PRIMARY KEY (id);


--
-- TOC entry 3774 (class 2606 OID 17677)
-- Name: keycloak_group constraint_group; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.keycloak_group
    ADD CONSTRAINT constraint_group PRIMARY KEY (id);


--
-- TOC entry 3755 (class 2606 OID 17679)
-- Name: group_attribute constraint_group_attribute_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.group_attribute
    ADD CONSTRAINT constraint_group_attribute_pk PRIMARY KEY (id);


--
-- TOC entry 3759 (class 2606 OID 17681)
-- Name: group_role_mapping constraint_group_role; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.group_role_mapping
    ADD CONSTRAINT constraint_group_role PRIMARY KEY (role_id, group_id);


--
-- TOC entry 3769 (class 2606 OID 17683)
-- Name: identity_provider_mapper constraint_idpm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider_mapper
    ADD CONSTRAINT constraint_idpm PRIMARY KEY (id);


--
-- TOC entry 3772 (class 2606 OID 17685)
-- Name: idp_mapper_config constraint_idpmconfig; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.idp_mapper_config
    ADD CONSTRAINT constraint_idpmconfig PRIMARY KEY (idp_mapper_id, name);


--
-- TOC entry 3784 (class 2606 OID 17687)
-- Name: migration_model constraint_migmod; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.migration_model
    ADD CONSTRAINT constraint_migmod PRIMARY KEY (id);


--
-- TOC entry 3787 (class 2606 OID 17689)
-- Name: offline_client_session constraint_offl_cl_ses_pk3; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.offline_client_session
    ADD CONSTRAINT constraint_offl_cl_ses_pk3 PRIMARY KEY (user_session_id, client_id, client_storage_provider, external_client_id, offline_flag);


--
-- TOC entry 3791 (class 2606 OID 17691)
-- Name: offline_user_session constraint_offl_us_ses_pk2; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.offline_user_session
    ADD CONSTRAINT constraint_offl_us_ses_pk2 PRIMARY KEY (user_session_id, offline_flag);


--
-- TOC entry 3799 (class 2606 OID 17693)
-- Name: protocol_mapper constraint_pcm; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.protocol_mapper
    ADD CONSTRAINT constraint_pcm PRIMARY KEY (id);


--
-- TOC entry 3803 (class 2606 OID 17695)
-- Name: protocol_mapper_config constraint_pmconfig; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.protocol_mapper_config
    ADD CONSTRAINT constraint_pmconfig PRIMARY KEY (protocol_mapper_id, name);


--
-- TOC entry 3833 (class 2606 OID 17697)
-- Name: redirect_uris constraint_redirect_uris; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.redirect_uris
    ADD CONSTRAINT constraint_redirect_uris PRIMARY KEY (client_id, value);


--
-- TOC entry 3836 (class 2606 OID 17699)
-- Name: required_action_config constraint_req_act_cfg_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.required_action_config
    ADD CONSTRAINT constraint_req_act_cfg_pk PRIMARY KEY (required_action_id, name);


--
-- TOC entry 3838 (class 2606 OID 17701)
-- Name: required_action_provider constraint_req_act_prv_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.required_action_provider
    ADD CONSTRAINT constraint_req_act_prv_pk PRIMARY KEY (id);


--
-- TOC entry 3915 (class 2606 OID 17703)
-- Name: user_required_action constraint_required_action; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_required_action
    ADD CONSTRAINT constraint_required_action PRIMARY KEY (required_action, user_id);


--
-- TOC entry 3870 (class 2606 OID 17705)
-- Name: resource_uris constraint_resour_uris_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_uris
    ADD CONSTRAINT constraint_resour_uris_pk PRIMARY KEY (resource_id, value);


--
-- TOC entry 3872 (class 2606 OID 17707)
-- Name: role_attribute constraint_role_attribute_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.role_attribute
    ADD CONSTRAINT constraint_role_attribute_pk PRIMARY KEY (id);


--
-- TOC entry 3881 (class 2606 OID 17709)
-- Name: user_attribute constraint_user_attribute_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_attribute
    ADD CONSTRAINT constraint_user_attribute_pk PRIMARY KEY (id);


--
-- TOC entry 3912 (class 2606 OID 17711)
-- Name: user_group_membership constraint_user_group; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_group_membership
    ADD CONSTRAINT constraint_user_group PRIMARY KEY (group_id, user_id);


--
-- TOC entry 3923 (class 2606 OID 17713)
-- Name: user_session_note constraint_usn_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_session_note
    ADD CONSTRAINT constraint_usn_pk PRIMARY KEY (user_session, name);


--
-- TOC entry 3927 (class 2606 OID 17715)
-- Name: web_origins constraint_web_origins; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.web_origins
    ADD CONSTRAINT constraint_web_origins PRIMARY KEY (client_id, value);


--
-- TOC entry 3714 (class 2606 OID 17717)
-- Name: databasechangeloglock databasechangeloglock_pkey; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.databasechangeloglock
    ADD CONSTRAINT databasechangeloglock_pkey PRIMARY KEY (id);


--
-- TOC entry 3677 (class 2606 OID 17719)
-- Name: client_scope_attributes pk_cl_tmpl_attr; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope_attributes
    ADD CONSTRAINT pk_cl_tmpl_attr PRIMARY KEY (scope_id, name);


--
-- TOC entry 3672 (class 2606 OID 17721)
-- Name: client_scope pk_cli_template; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope
    ADD CONSTRAINT pk_cli_template PRIMARY KEY (id);


--
-- TOC entry 3849 (class 2606 OID 17723)
-- Name: resource_server pk_resource_server; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server
    ADD CONSTRAINT pk_resource_server PRIMARY KEY (id);


--
-- TOC entry 3685 (class 2606 OID 17725)
-- Name: client_scope_role_mapping pk_template_scope; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope_role_mapping
    ADD CONSTRAINT pk_template_scope PRIMARY KEY (scope_id, role_id);


--
-- TOC entry 3718 (class 2606 OID 17727)
-- Name: default_client_scope r_def_cli_scope_bind; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.default_client_scope
    ADD CONSTRAINT r_def_cli_scope_bind PRIMARY KEY (realm_id, scope_id);


--
-- TOC entry 3824 (class 2606 OID 17729)
-- Name: realm_localizations realm_localizations_pkey; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_localizations
    ADD CONSTRAINT realm_localizations_pkey PRIMARY KEY (realm_id, locale);


--
-- TOC entry 3841 (class 2606 OID 17731)
-- Name: resource_attribute res_attr_pk; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_attribute
    ADD CONSTRAINT res_attr_pk PRIMARY KEY (id);


--
-- TOC entry 3776 (class 2606 OID 17733)
-- Name: keycloak_group sibling_names; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.keycloak_group
    ADD CONSTRAINT sibling_names UNIQUE (realm_id, parent_group, name);


--
-- TOC entry 3765 (class 2606 OID 17735)
-- Name: identity_provider uk_2daelwnibji49avxsrtuf6xj33; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider
    ADD CONSTRAINT uk_2daelwnibji49avxsrtuf6xj33 UNIQUE (provider_alias, realm_id);


--
-- TOC entry 3660 (class 2606 OID 17737)
-- Name: client uk_b71cjlbenv945rb6gcon438at; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client
    ADD CONSTRAINT uk_b71cjlbenv945rb6gcon438at UNIQUE (realm_id, client_id);


--
-- TOC entry 3674 (class 2606 OID 17739)
-- Name: client_scope uk_cli_scope; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope
    ADD CONSTRAINT uk_cli_scope UNIQUE (realm_id, name);


--
-- TOC entry 3897 (class 2606 OID 17741)
-- Name: user_entity uk_dykn684sl8up1crfei6eckhd7; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_entity
    ADD CONSTRAINT uk_dykn684sl8up1crfei6eckhd7 UNIQUE (realm_id, email_constraint);


--
-- TOC entry 3863 (class 2606 OID 17743)
-- Name: resource_server_resource uk_frsr6t700s9v50bu18ws5ha6; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_resource
    ADD CONSTRAINT uk_frsr6t700s9v50bu18ws5ha6 UNIQUE (name, owner, resource_server_id);


--
-- TOC entry 3853 (class 2606 OID 17745)
-- Name: resource_server_perm_ticket uk_frsr6t700s9v50bu18ws5pmt; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT uk_frsr6t700s9v50bu18ws5pmt UNIQUE (owner, requester, resource_server_id, resource_id, scope_id);


--
-- TOC entry 3858 (class 2606 OID 17747)
-- Name: resource_server_policy uk_frsrpt700s9v50bu18ws5ha6; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_policy
    ADD CONSTRAINT uk_frsrpt700s9v50bu18ws5ha6 UNIQUE (name, resource_server_id);


--
-- TOC entry 3868 (class 2606 OID 17749)
-- Name: resource_server_scope uk_frsrst700s9v50bu18ws5ha6; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_scope
    ADD CONSTRAINT uk_frsrst700s9v50bu18ws5ha6 UNIQUE (name, resource_server_id);


--
-- TOC entry 3888 (class 2606 OID 17751)
-- Name: user_consent uk_jkuwuvd56ontgsuhogm8uewrt; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_consent
    ADD CONSTRAINT uk_jkuwuvd56ontgsuhogm8uewrt UNIQUE (client_id, client_storage_provider, external_client_id, user_id);


--
-- TOC entry 3808 (class 2606 OID 17753)
-- Name: realm uk_orvsdmla56612eaefiq6wl5oi; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm
    ADD CONSTRAINT uk_orvsdmla56612eaefiq6wl5oi UNIQUE (name);


--
-- TOC entry 3899 (class 2606 OID 17755)
-- Name: user_entity uk_ru8tt6t700s9v50bu18ws5ha6; Type: CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_entity
    ADD CONSTRAINT uk_ru8tt6t700s9v50bu18ws5ha6 UNIQUE (realm_id, username);


--
-- TOC entry 3638 (class 1259 OID 17756)
-- Name: idx_admin_event_time; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_admin_event_time ON public.admin_event_entity USING btree (realm_id, admin_event_time);


--
-- TOC entry 3641 (class 1259 OID 17757)
-- Name: idx_assoc_pol_assoc_pol_id; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_assoc_pol_assoc_pol_id ON public.associated_policy USING btree (associated_policy_id);


--
-- TOC entry 3651 (class 1259 OID 17758)
-- Name: idx_auth_config_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_auth_config_realm ON public.authenticator_config USING btree (realm_id);


--
-- TOC entry 3644 (class 1259 OID 17759)
-- Name: idx_auth_exec_flow; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_auth_exec_flow ON public.authentication_execution USING btree (flow_id);


--
-- TOC entry 3645 (class 1259 OID 17760)
-- Name: idx_auth_exec_realm_flow; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_auth_exec_realm_flow ON public.authentication_execution USING btree (realm_id, flow_id);


--
-- TOC entry 3648 (class 1259 OID 17761)
-- Name: idx_auth_flow_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_auth_flow_realm ON public.authentication_flow USING btree (realm_id);


--
-- TOC entry 3680 (class 1259 OID 17762)
-- Name: idx_cl_clscope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_cl_clscope ON public.client_scope_client USING btree (scope_id);


--
-- TOC entry 3658 (class 1259 OID 17763)
-- Name: idx_client_id; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_client_id ON public.client USING btree (client_id);


--
-- TOC entry 3667 (class 1259 OID 17764)
-- Name: idx_client_init_acc_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_client_init_acc_realm ON public.client_initial_access USING btree (realm_id);


--
-- TOC entry 3688 (class 1259 OID 17765)
-- Name: idx_client_session_session; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_client_session_session ON public.client_session USING btree (session_id);


--
-- TOC entry 3675 (class 1259 OID 17766)
-- Name: idx_clscope_attrs; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_clscope_attrs ON public.client_scope_attributes USING btree (scope_id);


--
-- TOC entry 3681 (class 1259 OID 17767)
-- Name: idx_clscope_cl; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_clscope_cl ON public.client_scope_client USING btree (client_id);


--
-- TOC entry 3800 (class 1259 OID 17768)
-- Name: idx_clscope_protmap; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_clscope_protmap ON public.protocol_mapper USING btree (client_scope_id);


--
-- TOC entry 3682 (class 1259 OID 17769)
-- Name: idx_clscope_role; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_clscope_role ON public.client_scope_role_mapping USING btree (scope_id);


--
-- TOC entry 3705 (class 1259 OID 17770)
-- Name: idx_compo_config_compo; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_compo_config_compo ON public.component_config USING btree (component_id);


--
-- TOC entry 3701 (class 1259 OID 17771)
-- Name: idx_component_provider_type; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_component_provider_type ON public.component USING btree (provider_type);


--
-- TOC entry 3702 (class 1259 OID 17772)
-- Name: idx_component_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_component_realm ON public.component USING btree (realm_id);


--
-- TOC entry 3708 (class 1259 OID 17773)
-- Name: idx_composite; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_composite ON public.composite_role USING btree (composite);


--
-- TOC entry 3709 (class 1259 OID 17774)
-- Name: idx_composite_child; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_composite_child ON public.composite_role USING btree (child_role);


--
-- TOC entry 3715 (class 1259 OID 17775)
-- Name: idx_defcls_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_defcls_realm ON public.default_client_scope USING btree (realm_id);


--
-- TOC entry 3716 (class 1259 OID 17776)
-- Name: idx_defcls_scope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_defcls_scope ON public.default_client_scope USING btree (scope_id);


--
-- TOC entry 3721 (class 1259 OID 17777)
-- Name: idx_event_time; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_event_time ON public.event_entity USING btree (realm_id, event_time);


--
-- TOC entry 3750 (class 1259 OID 17778)
-- Name: idx_fedidentity_feduser; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fedidentity_feduser ON public.federated_identity USING btree (federated_user_id);


--
-- TOC entry 3751 (class 1259 OID 17779)
-- Name: idx_fedidentity_user; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fedidentity_user ON public.federated_identity USING btree (user_id);


--
-- TOC entry 3724 (class 1259 OID 17780)
-- Name: idx_fu_attribute; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_attribute ON public.fed_user_attribute USING btree (user_id, realm_id, name);


--
-- TOC entry 3727 (class 1259 OID 17781)
-- Name: idx_fu_cnsnt_ext; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_cnsnt_ext ON public.fed_user_consent USING btree (user_id, client_storage_provider, external_client_id);


--
-- TOC entry 3728 (class 1259 OID 17782)
-- Name: idx_fu_consent; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_consent ON public.fed_user_consent USING btree (user_id, client_id);


--
-- TOC entry 3729 (class 1259 OID 17783)
-- Name: idx_fu_consent_ru; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_consent_ru ON public.fed_user_consent USING btree (realm_id, user_id);


--
-- TOC entry 3734 (class 1259 OID 17784)
-- Name: idx_fu_credential; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_credential ON public.fed_user_credential USING btree (user_id, type);


--
-- TOC entry 3735 (class 1259 OID 17785)
-- Name: idx_fu_credential_ru; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_credential_ru ON public.fed_user_credential USING btree (realm_id, user_id);


--
-- TOC entry 3738 (class 1259 OID 17786)
-- Name: idx_fu_group_membership; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_group_membership ON public.fed_user_group_membership USING btree (user_id, group_id);


--
-- TOC entry 3739 (class 1259 OID 17787)
-- Name: idx_fu_group_membership_ru; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_group_membership_ru ON public.fed_user_group_membership USING btree (realm_id, user_id);


--
-- TOC entry 3742 (class 1259 OID 17788)
-- Name: idx_fu_required_action; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_required_action ON public.fed_user_required_action USING btree (user_id, required_action);


--
-- TOC entry 3743 (class 1259 OID 17789)
-- Name: idx_fu_required_action_ru; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_required_action_ru ON public.fed_user_required_action USING btree (realm_id, user_id);


--
-- TOC entry 3746 (class 1259 OID 17790)
-- Name: idx_fu_role_mapping; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_role_mapping ON public.fed_user_role_mapping USING btree (user_id, role_id);


--
-- TOC entry 3747 (class 1259 OID 17791)
-- Name: idx_fu_role_mapping_ru; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_fu_role_mapping_ru ON public.fed_user_role_mapping USING btree (realm_id, user_id);


--
-- TOC entry 3756 (class 1259 OID 17792)
-- Name: idx_group_att_by_name_value; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_group_att_by_name_value ON public.group_attribute USING btree (name, ((value)::character varying(250)));


--
-- TOC entry 3757 (class 1259 OID 17793)
-- Name: idx_group_attr_group; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_group_attr_group ON public.group_attribute USING btree (group_id);


--
-- TOC entry 3760 (class 1259 OID 17794)
-- Name: idx_group_role_mapp_group; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_group_role_mapp_group ON public.group_role_mapping USING btree (group_id);


--
-- TOC entry 3770 (class 1259 OID 17795)
-- Name: idx_id_prov_mapp_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_id_prov_mapp_realm ON public.identity_provider_mapper USING btree (realm_id);


--
-- TOC entry 3763 (class 1259 OID 17796)
-- Name: idx_ident_prov_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_ident_prov_realm ON public.identity_provider USING btree (realm_id);


--
-- TOC entry 3781 (class 1259 OID 17797)
-- Name: idx_keycloak_role_client; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_keycloak_role_client ON public.keycloak_role USING btree (client);


--
-- TOC entry 3782 (class 1259 OID 17798)
-- Name: idx_keycloak_role_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_keycloak_role_realm ON public.keycloak_role USING btree (realm);


--
-- TOC entry 3788 (class 1259 OID 17799)
-- Name: idx_offline_css_preload; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_offline_css_preload ON public.offline_client_session USING btree (client_id, offline_flag);


--
-- TOC entry 3792 (class 1259 OID 17800)
-- Name: idx_offline_uss_by_user; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_offline_uss_by_user ON public.offline_user_session USING btree (user_id, realm_id, offline_flag);


--
-- TOC entry 3793 (class 1259 OID 17801)
-- Name: idx_offline_uss_by_usersess; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_offline_uss_by_usersess ON public.offline_user_session USING btree (realm_id, offline_flag, user_session_id);


--
-- TOC entry 3794 (class 1259 OID 17802)
-- Name: idx_offline_uss_createdon; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_offline_uss_createdon ON public.offline_user_session USING btree (created_on);


--
-- TOC entry 3795 (class 1259 OID 17803)
-- Name: idx_offline_uss_preload; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_offline_uss_preload ON public.offline_user_session USING btree (offline_flag, created_on, user_session_id);


--
-- TOC entry 3801 (class 1259 OID 17804)
-- Name: idx_protocol_mapper_client; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_protocol_mapper_client ON public.protocol_mapper USING btree (client_id);


--
-- TOC entry 3811 (class 1259 OID 17805)
-- Name: idx_realm_attr_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_attr_realm ON public.realm_attribute USING btree (realm_id);


--
-- TOC entry 3670 (class 1259 OID 17806)
-- Name: idx_realm_clscope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_clscope ON public.client_scope USING btree (realm_id);


--
-- TOC entry 3816 (class 1259 OID 17807)
-- Name: idx_realm_def_grp_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_def_grp_realm ON public.realm_default_groups USING btree (realm_id);


--
-- TOC entry 3822 (class 1259 OID 17808)
-- Name: idx_realm_evt_list_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_evt_list_realm ON public.realm_events_listeners USING btree (realm_id);


--
-- TOC entry 3819 (class 1259 OID 17809)
-- Name: idx_realm_evt_types_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_evt_types_realm ON public.realm_enabled_event_types USING btree (realm_id);


--
-- TOC entry 3806 (class 1259 OID 17810)
-- Name: idx_realm_master_adm_cli; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_master_adm_cli ON public.realm USING btree (master_admin_client);


--
-- TOC entry 3831 (class 1259 OID 17811)
-- Name: idx_realm_supp_local_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_realm_supp_local_realm ON public.realm_supported_locales USING btree (realm_id);


--
-- TOC entry 3834 (class 1259 OID 17812)
-- Name: idx_redir_uri_client; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_redir_uri_client ON public.redirect_uris USING btree (client_id);


--
-- TOC entry 3839 (class 1259 OID 17813)
-- Name: idx_req_act_prov_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_req_act_prov_realm ON public.required_action_provider USING btree (realm_id);


--
-- TOC entry 3844 (class 1259 OID 17814)
-- Name: idx_res_policy_policy; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_res_policy_policy ON public.resource_policy USING btree (policy_id);


--
-- TOC entry 3847 (class 1259 OID 17815)
-- Name: idx_res_scope_scope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_res_scope_scope ON public.resource_scope USING btree (scope_id);


--
-- TOC entry 3856 (class 1259 OID 17816)
-- Name: idx_res_serv_pol_res_serv; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_res_serv_pol_res_serv ON public.resource_server_policy USING btree (resource_server_id);


--
-- TOC entry 3861 (class 1259 OID 17817)
-- Name: idx_res_srv_res_res_srv; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_res_srv_res_res_srv ON public.resource_server_resource USING btree (resource_server_id);


--
-- TOC entry 3866 (class 1259 OID 17818)
-- Name: idx_res_srv_scope_res_srv; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_res_srv_scope_res_srv ON public.resource_server_scope USING btree (resource_server_id);


--
-- TOC entry 3873 (class 1259 OID 17819)
-- Name: idx_role_attribute; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_role_attribute ON public.role_attribute USING btree (role_id);


--
-- TOC entry 3683 (class 1259 OID 17820)
-- Name: idx_role_clscope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_role_clscope ON public.client_scope_role_mapping USING btree (role_id);


--
-- TOC entry 3876 (class 1259 OID 17821)
-- Name: idx_scope_mapping_role; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_scope_mapping_role ON public.scope_mapping USING btree (role_id);


--
-- TOC entry 3879 (class 1259 OID 17822)
-- Name: idx_scope_policy_policy; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_scope_policy_policy ON public.scope_policy USING btree (policy_id);


--
-- TOC entry 3785 (class 1259 OID 17823)
-- Name: idx_update_time; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_update_time ON public.migration_model USING btree (update_time);


--
-- TOC entry 3789 (class 1259 OID 17824)
-- Name: idx_us_sess_id_on_cl_sess; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_us_sess_id_on_cl_sess ON public.offline_client_session USING btree (user_session_id);


--
-- TOC entry 3891 (class 1259 OID 17825)
-- Name: idx_usconsent_clscope; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_usconsent_clscope ON public.user_consent_client_scope USING btree (user_consent_id);


--
-- TOC entry 3882 (class 1259 OID 17826)
-- Name: idx_user_attribute; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_attribute ON public.user_attribute USING btree (user_id);


--
-- TOC entry 3883 (class 1259 OID 17827)
-- Name: idx_user_attribute_name; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_attribute_name ON public.user_attribute USING btree (name, value);


--
-- TOC entry 3886 (class 1259 OID 17828)
-- Name: idx_user_consent; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_consent ON public.user_consent USING btree (user_id);


--
-- TOC entry 3712 (class 1259 OID 17829)
-- Name: idx_user_credential; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_credential ON public.credential USING btree (user_id);


--
-- TOC entry 3894 (class 1259 OID 17830)
-- Name: idx_user_email; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_email ON public.user_entity USING btree (email);


--
-- TOC entry 3913 (class 1259 OID 17831)
-- Name: idx_user_group_mapping; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_group_mapping ON public.user_group_membership USING btree (user_id);


--
-- TOC entry 3916 (class 1259 OID 17832)
-- Name: idx_user_reqactions; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_reqactions ON public.user_required_action USING btree (user_id);


--
-- TOC entry 3919 (class 1259 OID 17833)
-- Name: idx_user_role_mapping; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_role_mapping ON public.user_role_mapping USING btree (user_id);


--
-- TOC entry 3895 (class 1259 OID 17834)
-- Name: idx_user_service_account; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_user_service_account ON public.user_entity USING btree (realm_id, service_account_client_link);


--
-- TOC entry 3904 (class 1259 OID 17835)
-- Name: idx_usr_fed_map_fed_prv; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_usr_fed_map_fed_prv ON public.user_federation_mapper USING btree (federation_provider_id);


--
-- TOC entry 3905 (class 1259 OID 17836)
-- Name: idx_usr_fed_map_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_usr_fed_map_realm ON public.user_federation_mapper USING btree (realm_id);


--
-- TOC entry 3910 (class 1259 OID 17837)
-- Name: idx_usr_fed_prv_realm; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_usr_fed_prv_realm ON public.user_federation_provider USING btree (realm_id);


--
-- TOC entry 3928 (class 1259 OID 17838)
-- Name: idx_web_orig_client; Type: INDEX; Schema: public; Owner: iwallet
--

CREATE INDEX idx_web_orig_client ON public.web_origins USING btree (client_id);


--
-- TOC entry 3941 (class 2606 OID 17839)
-- Name: client_session_auth_status auth_status_constraint; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_auth_status
    ADD CONSTRAINT auth_status_constraint FOREIGN KEY (client_session) REFERENCES public.client_session(id);


--
-- TOC entry 3955 (class 2606 OID 17844)
-- Name: identity_provider fk2b4ebc52ae5c3b34; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider
    ADD CONSTRAINT fk2b4ebc52ae5c3b34 FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3935 (class 2606 OID 17849)
-- Name: client_attributes fk3c47c64beacca966; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_attributes
    ADD CONSTRAINT fk3c47c64beacca966 FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3952 (class 2606 OID 17854)
-- Name: federated_identity fk404288b92ef007a6; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.federated_identity
    ADD CONSTRAINT fk404288b92ef007a6 FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3937 (class 2606 OID 17859)
-- Name: client_node_registrations fk4129723ba992f594; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_node_registrations
    ADD CONSTRAINT fk4129723ba992f594 FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3942 (class 2606 OID 17864)
-- Name: client_session_note fk5edfb00ff51c2736; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_note
    ADD CONSTRAINT fk5edfb00ff51c2736 FOREIGN KEY (client_session) REFERENCES public.client_session(id);


--
-- TOC entry 4001 (class 2606 OID 17869)
-- Name: user_session_note fk5edfb00ff51d3472; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_session_note
    ADD CONSTRAINT fk5edfb00ff51d3472 FOREIGN KEY (user_session) REFERENCES public.user_session(id);


--
-- TOC entry 3944 (class 2606 OID 17874)
-- Name: client_session_role fk_11b7sgqw18i532811v7o2dv76; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_role
    ADD CONSTRAINT fk_11b7sgqw18i532811v7o2dv76 FOREIGN KEY (client_session) REFERENCES public.client_session(id);


--
-- TOC entry 3971 (class 2606 OID 17879)
-- Name: redirect_uris fk_1burs8pb4ouj97h5wuppahv9f; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.redirect_uris
    ADD CONSTRAINT fk_1burs8pb4ouj97h5wuppahv9f FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3997 (class 2606 OID 17884)
-- Name: user_federation_provider fk_1fj32f6ptolw2qy60cd8n01e8; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_provider
    ADD CONSTRAINT fk_1fj32f6ptolw2qy60cd8n01e8 FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3943 (class 2606 OID 17889)
-- Name: client_session_prot_mapper fk_33a8sgqw18i532811v7o2dk89; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session_prot_mapper
    ADD CONSTRAINT fk_33a8sgqw18i532811v7o2dk89 FOREIGN KEY (client_session) REFERENCES public.client_session(id);


--
-- TOC entry 3968 (class 2606 OID 17894)
-- Name: realm_required_credential fk_5hg65lybevavkqfki3kponh9v; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_required_credential
    ADD CONSTRAINT fk_5hg65lybevavkqfki3kponh9v FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3973 (class 2606 OID 17899)
-- Name: resource_attribute fk_5hrm2vlf9ql5fu022kqepovbr; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_attribute
    ADD CONSTRAINT fk_5hrm2vlf9ql5fu022kqepovbr FOREIGN KEY (resource_id) REFERENCES public.resource_server_resource(id);


--
-- TOC entry 3990 (class 2606 OID 17904)
-- Name: user_attribute fk_5hrm2vlf9ql5fu043kqepovbr; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_attribute
    ADD CONSTRAINT fk_5hrm2vlf9ql5fu043kqepovbr FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3999 (class 2606 OID 17909)
-- Name: user_required_action fk_6qj3w1jw9cvafhe19bwsiuvmd; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_required_action
    ADD CONSTRAINT fk_6qj3w1jw9cvafhe19bwsiuvmd FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3959 (class 2606 OID 17914)
-- Name: keycloak_role fk_6vyqfe4cn4wlq8r6kt5vdsj5c; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.keycloak_role
    ADD CONSTRAINT fk_6vyqfe4cn4wlq8r6kt5vdsj5c FOREIGN KEY (realm) REFERENCES public.realm(id);


--
-- TOC entry 3969 (class 2606 OID 17919)
-- Name: realm_smtp_config fk_70ej8xdxgxd0b9hh6180irr0o; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_smtp_config
    ADD CONSTRAINT fk_70ej8xdxgxd0b9hh6180irr0o FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3964 (class 2606 OID 17924)
-- Name: realm_attribute fk_8shxd6l3e9atqukacxgpffptw; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_attribute
    ADD CONSTRAINT fk_8shxd6l3e9atqukacxgpffptw FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3948 (class 2606 OID 17929)
-- Name: composite_role fk_a63wvekftu8jo1pnj81e7mce2; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.composite_role
    ADD CONSTRAINT fk_a63wvekftu8jo1pnj81e7mce2 FOREIGN KEY (composite) REFERENCES public.keycloak_role(id);


--
-- TOC entry 3931 (class 2606 OID 17934)
-- Name: authentication_execution fk_auth_exec_flow; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authentication_execution
    ADD CONSTRAINT fk_auth_exec_flow FOREIGN KEY (flow_id) REFERENCES public.authentication_flow(id);


--
-- TOC entry 3932 (class 2606 OID 17939)
-- Name: authentication_execution fk_auth_exec_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authentication_execution
    ADD CONSTRAINT fk_auth_exec_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3933 (class 2606 OID 17944)
-- Name: authentication_flow fk_auth_flow_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authentication_flow
    ADD CONSTRAINT fk_auth_flow_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3934 (class 2606 OID 17949)
-- Name: authenticator_config fk_auth_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.authenticator_config
    ADD CONSTRAINT fk_auth_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3940 (class 2606 OID 17954)
-- Name: client_session fk_b4ao2vcvat6ukau74wbwtfqo1; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_session
    ADD CONSTRAINT fk_b4ao2vcvat6ukau74wbwtfqo1 FOREIGN KEY (session_id) REFERENCES public.user_session(id);


--
-- TOC entry 4000 (class 2606 OID 17959)
-- Name: user_role_mapping fk_c4fqv34p1mbylloxang7b1q3l; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_role_mapping
    ADD CONSTRAINT fk_c4fqv34p1mbylloxang7b1q3l FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3938 (class 2606 OID 17964)
-- Name: client_scope_attributes fk_cl_scope_attr_scope; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope_attributes
    ADD CONSTRAINT fk_cl_scope_attr_scope FOREIGN KEY (scope_id) REFERENCES public.client_scope(id);


--
-- TOC entry 3939 (class 2606 OID 17969)
-- Name: client_scope_role_mapping fk_cl_scope_rm_scope; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_scope_role_mapping
    ADD CONSTRAINT fk_cl_scope_rm_scope FOREIGN KEY (scope_id) REFERENCES public.client_scope(id);


--
-- TOC entry 3945 (class 2606 OID 17974)
-- Name: client_user_session_note fk_cl_usr_ses_note; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_user_session_note
    ADD CONSTRAINT fk_cl_usr_ses_note FOREIGN KEY (client_session) REFERENCES public.client_session(id);


--
-- TOC entry 3961 (class 2606 OID 17979)
-- Name: protocol_mapper fk_cli_scope_mapper; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.protocol_mapper
    ADD CONSTRAINT fk_cli_scope_mapper FOREIGN KEY (client_scope_id) REFERENCES public.client_scope(id);


--
-- TOC entry 3936 (class 2606 OID 17984)
-- Name: client_initial_access fk_client_init_acc_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.client_initial_access
    ADD CONSTRAINT fk_client_init_acc_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3947 (class 2606 OID 17989)
-- Name: component_config fk_component_config; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.component_config
    ADD CONSTRAINT fk_component_config FOREIGN KEY (component_id) REFERENCES public.component(id);


--
-- TOC entry 3946 (class 2606 OID 17994)
-- Name: component fk_component_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.component
    ADD CONSTRAINT fk_component_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3965 (class 2606 OID 17999)
-- Name: realm_default_groups fk_def_groups_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_default_groups
    ADD CONSTRAINT fk_def_groups_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3996 (class 2606 OID 18004)
-- Name: user_federation_mapper_config fk_fedmapper_cfg; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_mapper_config
    ADD CONSTRAINT fk_fedmapper_cfg FOREIGN KEY (user_federation_mapper_id) REFERENCES public.user_federation_mapper(id);


--
-- TOC entry 3994 (class 2606 OID 18009)
-- Name: user_federation_mapper fk_fedmapperpm_fedprv; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_mapper
    ADD CONSTRAINT fk_fedmapperpm_fedprv FOREIGN KEY (federation_provider_id) REFERENCES public.user_federation_provider(id);


--
-- TOC entry 3995 (class 2606 OID 18014)
-- Name: user_federation_mapper fk_fedmapperpm_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_mapper
    ADD CONSTRAINT fk_fedmapperpm_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3929 (class 2606 OID 18019)
-- Name: associated_policy fk_frsr5s213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.associated_policy
    ADD CONSTRAINT fk_frsr5s213xcx4wnkog82ssrfy FOREIGN KEY (associated_policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3988 (class 2606 OID 18024)
-- Name: scope_policy fk_frsrasp13xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.scope_policy
    ADD CONSTRAINT fk_frsrasp13xcx4wnkog82ssrfy FOREIGN KEY (policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3978 (class 2606 OID 18029)
-- Name: resource_server_perm_ticket fk_frsrho213xcx4wnkog82sspmt; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT fk_frsrho213xcx4wnkog82sspmt FOREIGN KEY (resource_server_id) REFERENCES public.resource_server(id);


--
-- TOC entry 3983 (class 2606 OID 18034)
-- Name: resource_server_resource fk_frsrho213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_resource
    ADD CONSTRAINT fk_frsrho213xcx4wnkog82ssrfy FOREIGN KEY (resource_server_id) REFERENCES public.resource_server(id);


--
-- TOC entry 3979 (class 2606 OID 18039)
-- Name: resource_server_perm_ticket fk_frsrho213xcx4wnkog83sspmt; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT fk_frsrho213xcx4wnkog83sspmt FOREIGN KEY (resource_id) REFERENCES public.resource_server_resource(id);


--
-- TOC entry 3980 (class 2606 OID 18044)
-- Name: resource_server_perm_ticket fk_frsrho213xcx4wnkog84sspmt; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT fk_frsrho213xcx4wnkog84sspmt FOREIGN KEY (scope_id) REFERENCES public.resource_server_scope(id);


--
-- TOC entry 3930 (class 2606 OID 18049)
-- Name: associated_policy fk_frsrpas14xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.associated_policy
    ADD CONSTRAINT fk_frsrpas14xcx4wnkog82ssrfy FOREIGN KEY (policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3989 (class 2606 OID 18054)
-- Name: scope_policy fk_frsrpass3xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.scope_policy
    ADD CONSTRAINT fk_frsrpass3xcx4wnkog82ssrfy FOREIGN KEY (scope_id) REFERENCES public.resource_server_scope(id);


--
-- TOC entry 3981 (class 2606 OID 18059)
-- Name: resource_server_perm_ticket fk_frsrpo2128cx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_perm_ticket
    ADD CONSTRAINT fk_frsrpo2128cx4wnkog82ssrfy FOREIGN KEY (policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3982 (class 2606 OID 18064)
-- Name: resource_server_policy fk_frsrpo213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_policy
    ADD CONSTRAINT fk_frsrpo213xcx4wnkog82ssrfy FOREIGN KEY (resource_server_id) REFERENCES public.resource_server(id);


--
-- TOC entry 3976 (class 2606 OID 18069)
-- Name: resource_scope fk_frsrpos13xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_scope
    ADD CONSTRAINT fk_frsrpos13xcx4wnkog82ssrfy FOREIGN KEY (resource_id) REFERENCES public.resource_server_resource(id);


--
-- TOC entry 3974 (class 2606 OID 18074)
-- Name: resource_policy fk_frsrpos53xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_policy
    ADD CONSTRAINT fk_frsrpos53xcx4wnkog82ssrfy FOREIGN KEY (resource_id) REFERENCES public.resource_server_resource(id);


--
-- TOC entry 3975 (class 2606 OID 18079)
-- Name: resource_policy fk_frsrpp213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_policy
    ADD CONSTRAINT fk_frsrpp213xcx4wnkog82ssrfy FOREIGN KEY (policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3977 (class 2606 OID 18084)
-- Name: resource_scope fk_frsrps213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_scope
    ADD CONSTRAINT fk_frsrps213xcx4wnkog82ssrfy FOREIGN KEY (scope_id) REFERENCES public.resource_server_scope(id);


--
-- TOC entry 3984 (class 2606 OID 18089)
-- Name: resource_server_scope fk_frsrso213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_server_scope
    ADD CONSTRAINT fk_frsrso213xcx4wnkog82ssrfy FOREIGN KEY (resource_server_id) REFERENCES public.resource_server(id);


--
-- TOC entry 3949 (class 2606 OID 18094)
-- Name: composite_role fk_gr7thllb9lu8q4vqa4524jjy8; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.composite_role
    ADD CONSTRAINT fk_gr7thllb9lu8q4vqa4524jjy8 FOREIGN KEY (child_role) REFERENCES public.keycloak_role(id);


--
-- TOC entry 3992 (class 2606 OID 18099)
-- Name: user_consent_client_scope fk_grntcsnt_clsc_usc; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_consent_client_scope
    ADD CONSTRAINT fk_grntcsnt_clsc_usc FOREIGN KEY (user_consent_id) REFERENCES public.user_consent(id);


--
-- TOC entry 3991 (class 2606 OID 18104)
-- Name: user_consent fk_grntcsnt_user; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_consent
    ADD CONSTRAINT fk_grntcsnt_user FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3953 (class 2606 OID 18109)
-- Name: group_attribute fk_group_attribute_group; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.group_attribute
    ADD CONSTRAINT fk_group_attribute_group FOREIGN KEY (group_id) REFERENCES public.keycloak_group(id);


--
-- TOC entry 3954 (class 2606 OID 18114)
-- Name: group_role_mapping fk_group_role_group; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.group_role_mapping
    ADD CONSTRAINT fk_group_role_group FOREIGN KEY (group_id) REFERENCES public.keycloak_group(id);


--
-- TOC entry 3966 (class 2606 OID 18119)
-- Name: realm_enabled_event_types fk_h846o4h0w8epx5nwedrf5y69j; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_enabled_event_types
    ADD CONSTRAINT fk_h846o4h0w8epx5nwedrf5y69j FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3967 (class 2606 OID 18124)
-- Name: realm_events_listeners fk_h846o4h0w8epx5nxev9f5y69j; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_events_listeners
    ADD CONSTRAINT fk_h846o4h0w8epx5nxev9f5y69j FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3957 (class 2606 OID 18129)
-- Name: identity_provider_mapper fk_idpm_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider_mapper
    ADD CONSTRAINT fk_idpm_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3958 (class 2606 OID 18134)
-- Name: idp_mapper_config fk_idpmconfig; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.idp_mapper_config
    ADD CONSTRAINT fk_idpmconfig FOREIGN KEY (idp_mapper_id) REFERENCES public.identity_provider_mapper(id);


--
-- TOC entry 4002 (class 2606 OID 18139)
-- Name: web_origins fk_lojpho213xcx4wnkog82ssrfy; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.web_origins
    ADD CONSTRAINT fk_lojpho213xcx4wnkog82ssrfy FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3987 (class 2606 OID 18144)
-- Name: scope_mapping fk_ouse064plmlr732lxjcn1q5f1; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.scope_mapping
    ADD CONSTRAINT fk_ouse064plmlr732lxjcn1q5f1 FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3962 (class 2606 OID 18149)
-- Name: protocol_mapper fk_pcm_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.protocol_mapper
    ADD CONSTRAINT fk_pcm_realm FOREIGN KEY (client_id) REFERENCES public.client(id);


--
-- TOC entry 3950 (class 2606 OID 18154)
-- Name: credential fk_pfyr0glasqyl0dei3kl69r6v0; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.credential
    ADD CONSTRAINT fk_pfyr0glasqyl0dei3kl69r6v0 FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3963 (class 2606 OID 18159)
-- Name: protocol_mapper_config fk_pmconfig; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.protocol_mapper_config
    ADD CONSTRAINT fk_pmconfig FOREIGN KEY (protocol_mapper_id) REFERENCES public.protocol_mapper(id);


--
-- TOC entry 3951 (class 2606 OID 18164)
-- Name: default_client_scope fk_r_def_cli_scope_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.default_client_scope
    ADD CONSTRAINT fk_r_def_cli_scope_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3972 (class 2606 OID 18169)
-- Name: required_action_provider fk_req_act_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.required_action_provider
    ADD CONSTRAINT fk_req_act_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3985 (class 2606 OID 18174)
-- Name: resource_uris fk_resource_server_uris; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.resource_uris
    ADD CONSTRAINT fk_resource_server_uris FOREIGN KEY (resource_id) REFERENCES public.resource_server_resource(id);


--
-- TOC entry 3986 (class 2606 OID 18179)
-- Name: role_attribute fk_role_attribute_id; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.role_attribute
    ADD CONSTRAINT fk_role_attribute_id FOREIGN KEY (role_id) REFERENCES public.keycloak_role(id);


--
-- TOC entry 3970 (class 2606 OID 18184)
-- Name: realm_supported_locales fk_supported_locales_realm; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.realm_supported_locales
    ADD CONSTRAINT fk_supported_locales_realm FOREIGN KEY (realm_id) REFERENCES public.realm(id);


--
-- TOC entry 3993 (class 2606 OID 18189)
-- Name: user_federation_config fk_t13hpu1j94r2ebpekr39x5eu5; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_federation_config
    ADD CONSTRAINT fk_t13hpu1j94r2ebpekr39x5eu5 FOREIGN KEY (user_federation_provider_id) REFERENCES public.user_federation_provider(id);


--
-- TOC entry 3998 (class 2606 OID 18194)
-- Name: user_group_membership fk_user_group_user; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.user_group_membership
    ADD CONSTRAINT fk_user_group_user FOREIGN KEY (user_id) REFERENCES public.user_entity(id);


--
-- TOC entry 3960 (class 2606 OID 18199)
-- Name: policy_config fkdc34197cf864c4e43; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.policy_config
    ADD CONSTRAINT fkdc34197cf864c4e43 FOREIGN KEY (policy_id) REFERENCES public.resource_server_policy(id);


--
-- TOC entry 3956 (class 2606 OID 18204)
-- Name: identity_provider_config fkdc4897cf864c4e43; Type: FK CONSTRAINT; Schema: public; Owner: iwallet
--

ALTER TABLE ONLY public.identity_provider_config
    ADD CONSTRAINT fkdc4897cf864c4e43 FOREIGN KEY (identity_provider_id) REFERENCES public.identity_provider(internal_id);


-- Completed on 2025-07-09 14:18:21 IST

--
-- PostgreSQL database dump complete
--
