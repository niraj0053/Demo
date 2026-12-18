--
-- PostgreSQL database dump
--

-- Dumped from database version 15.13 (Debian 15.13-1.pgdg120+1)
-- Dumped by pg_dump version 17.5 (Ubuntu 17.5-1.pgdg22.04+1)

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

--
-- Name: iam; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE iam WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\connect iam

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

--
-- Name: pg_stat_statements; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pg_stat_statements WITH SCHEMA public;


--
-- Name: EXTENSION pg_stat_statements; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pg_stat_statements IS 'track planning and execution statistics of all SQL statements executed';


--
-- Name: truncate_tables(character varying); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.truncate_tables(username character varying) RETURNS void
    LANGUAGE plpgsql
    AS $$
DECLARE
    statements CURSOR FOR
        SELECT tablename FROM pg_tables
        WHERE tableowner = username AND schemaname = 'public';
BEGIN
    FOR stmt IN statements LOOP
        EXECUTE 'TRUNCATE TABLE ' || quote_ident(stmt.tablename) || ' CASCADE;';
    END LOOP;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: applicationExceptionRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."applicationExceptionRepository" (
    defined_error_code character varying NOT NULL,
    error_code character varying NOT NULL,
    application_exception character varying NOT NULL
);


--
-- Name: authCodeMappingRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."authCodeMappingRepository" (
    user_id character varying NOT NULL,
    mobile_number character varying NOT NULL,
    auth_code character varying NOT NULL,
    auth_code_mapping character varying NOT NULL
);


--
-- Name: domainConfigurationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."domainConfigurationRepository" (
    domain_configuration_id character varying NOT NULL,
    "domainConfiguration" character varying NOT NULL
);


--
-- Name: iamUserPasswordMappingRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."iamUserPasswordMappingRepository" (
    user_id character varying NOT NULL,
    iam_user_password_mapping character varying NOT NULL
);


--
-- Name: iwallet.iam.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'iam'::name);


--
-- Name: iwallet.iam.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'iam'::name);


--
-- Name: iwallet.iam.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.iam.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.slow_query" AS
 SELECT pg_user.usename,
    pg_stat_statements.userid,
    pg_database.datname,
    pg_stat_statements.dbid,
    pg_stat_statements.query,
    pg_stat_statements.calls,
    pg_stat_statements.total_exec_time,
    pg_stat_statements.min_exec_time,
    pg_stat_statements.max_exec_time,
    pg_stat_statements.mean_exec_time
   FROM ((public.pg_stat_statements
     JOIN pg_user ON ((pg_user.usesysid = pg_stat_statements.userid)))
     JOIN pg_database ON ((pg_database.oid = pg_stat_statements.dbid)))
  WHERE ((pg_user.usename = 'iam'::name) AND (pg_database.datname = 'iam'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.iam.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.insert_query" AS
 SELECT "iwallet.iam.slow_query".usename,
    "iwallet.iam.slow_query".userid,
    "iwallet.iam.slow_query".datname,
    "iwallet.iam.slow_query".dbid,
    "iwallet.iam.slow_query".query,
    "iwallet.iam.slow_query".calls,
    "iwallet.iam.slow_query".total_exec_time,
    "iwallet.iam.slow_query".min_exec_time,
    "iwallet.iam.slow_query".max_exec_time,
    "iwallet.iam.slow_query".mean_exec_time
   FROM public."iwallet.iam.slow_query"
  WHERE ("iwallet.iam.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.iam.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.select_query" AS
 SELECT "iwallet.iam.slow_query".usename,
    "iwallet.iam.slow_query".userid,
    "iwallet.iam.slow_query".datname,
    "iwallet.iam.slow_query".dbid,
    "iwallet.iam.slow_query".query,
    "iwallet.iam.slow_query".calls,
    "iwallet.iam.slow_query".total_exec_time,
    "iwallet.iam.slow_query".min_exec_time,
    "iwallet.iam.slow_query".max_exec_time,
    "iwallet.iam.slow_query".mean_exec_time
   FROM public."iwallet.iam.slow_query"
  WHERE ("iwallet.iam.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.iam.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.iam.table_size" AS
 SELECT pg_statio_user_tables.relname AS table_name,
    pg_size_pretty(pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Total Size",
    pg_size_pretty(pg_indexes_size((pg_statio_user_tables.relid)::regclass)) AS "Index Size",
    pg_size_pretty(pg_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Actual Size"
   FROM pg_statio_user_tables
  ORDER BY (pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) DESC;


--
-- Name: notificationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."notificationRepository" (
    id uuid,
    aggregatetype character varying,
    aggregateid character varying,
    type character varying,
    payload character varying,
    event_id uuid NOT NULL,
    event_type character varying NOT NULL,
    event character varying NOT NULL
);


--
-- Name: programMngrDomainConfigurationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."programMngrDomainConfigurationRepository" (
    program_mngr_id character varying NOT NULL,
    "programMngrDomainConfiguration" character varying NOT NULL
);


--
-- Name: applicationExceptionRepository applicationExceptionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionRepository"
    ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);


--
-- Name: authCodeMappingRepository authCodeMappingRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."authCodeMappingRepository"
    ADD CONSTRAINT "authCodeMappingRepository_pkey" UNIQUE (user_id);


--
-- Name: domainConfigurationRepository domainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."domainConfigurationRepository"
    ADD CONSTRAINT "domainConfigurationRepository_pkey" PRIMARY KEY (domain_configuration_id);


--
-- Name: iamUserPasswordMappingRepository iamUserPasswordMappingRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."iamUserPasswordMappingRepository"
    ADD CONSTRAINT "iamUserPasswordMappingRepository_pkey" PRIMARY KEY (user_id);


--
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: programMngrDomainConfigurationRepository programMngrDomainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."programMngrDomainConfigurationRepository"
    ADD CONSTRAINT "programMngrDomainConfigurationRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."applicationExceptionRepository" TO iam;


--
-- Name: TABLE "authCodeMappingRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."authCodeMappingRepository" TO iam;


--
-- Name: TABLE "domainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."domainConfigurationRepository" TO iam;


--
-- Name: TABLE "iamUserPasswordMappingRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iamUserPasswordMappingRepository" TO iam;


--
-- Name: TABLE "iwallet.iam.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.db_connection" TO iam;


--
-- Name: TABLE "iwallet.iam.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.db_size" TO iam;


--
-- Name: TABLE "iwallet.iam.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.index_info" TO iam;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements TO iam;


--
-- Name: TABLE "iwallet.iam.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.slow_query" TO iam;


--
-- Name: TABLE "iwallet.iam.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.insert_query" TO iam;


--
-- Name: TABLE "iwallet.iam.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.select_query" TO iam;


--
-- Name: TABLE "iwallet.iam.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.iam.table_size" TO iam;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."notificationRepository" TO iam;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements_info TO iam;


--
-- Name: TABLE "programMngrDomainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."programMngrDomainConfigurationRepository" TO iam;


--
-- PostgreSQL database dump complete
--

