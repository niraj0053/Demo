--
-- PostgreSQL database dump
--


-- Dumped from database version 15.14 (Debian 15.14-1.pgdg13+1)
-- Dumped by pg_dump version 15.14 (Debian 15.14-1.pgdg13+1)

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
-- Name: customerMgmt; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "customerMgmt" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';
DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'customermgmt') THEN CREATE USER "customermgmt"; END IF; END $$;


\connect "customerMgmt"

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
-- Name: bankdetails; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bankdetails (
    program_mngr_id character varying NOT NULL,
    bank_details_id character varying NOT NULL,
    person_id character varying NOT NULL,
    bankdetails character varying NOT NULL
);


--
-- Name: customFieldRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."customFieldRepository" (
    custom_field_id character varying NOT NULL,
    custom_field character varying NOT NULL
);


--
-- Name: customerRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."customerRepository" (
    cif_number character varying NOT NULL,
    customer_id character varying NOT NULL,
    customer character varying NOT NULL,
    program_mngr_id character varying NOT NULL
);


--
-- Name: deviceRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."deviceRepository" (
    program_mngr_id character varying NOT NULL,
    person_id character varying NOT NULL,
    device_id character varying NOT NULL,
    device character varying NOT NULL,
    createdat timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: domainConfigurationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."domainConfigurationRepository" (
    domain_configuration_id character varying NOT NULL,
    "domainConfiguration" character varying NOT NULL
);


--
-- Name: groupDomainConfigurationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."groupDomainConfigurationRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    "groupDomainConfiguration" character varying NOT NULL
);


--
-- Name: groupPermissionRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."groupPermissionRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    "groupPermission" character varying NOT NULL
);


--
-- Name: groupRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."groupRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    "group" character varying NOT NULL
);


--
-- Name: iwallet.customermgmt.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'customerMgmt'::name);


--
-- Name: iwallet.customermgmt.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'customerMgmt'::name);


--
-- Name: iwallet.customermgmt.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.customermgmt.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.slow_query" AS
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
  WHERE ((pg_user.usename = 'customermgmt'::name) AND (pg_database.datname = 'customerMgmt'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.customermgmt.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.insert_query" AS
 SELECT "iwallet.customermgmt.slow_query".usename,
    "iwallet.customermgmt.slow_query".userid,
    "iwallet.customermgmt.slow_query".datname,
    "iwallet.customermgmt.slow_query".dbid,
    "iwallet.customermgmt.slow_query".query,
    "iwallet.customermgmt.slow_query".calls,
    "iwallet.customermgmt.slow_query".total_exec_time,
    "iwallet.customermgmt.slow_query".min_exec_time,
    "iwallet.customermgmt.slow_query".max_exec_time,
    "iwallet.customermgmt.slow_query".mean_exec_time
   FROM public."iwallet.customermgmt.slow_query"
  WHERE ("iwallet.customermgmt.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.customermgmt.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.select_query" AS
 SELECT "iwallet.customermgmt.slow_query".usename,
    "iwallet.customermgmt.slow_query".userid,
    "iwallet.customermgmt.slow_query".datname,
    "iwallet.customermgmt.slow_query".dbid,
    "iwallet.customermgmt.slow_query".query,
    "iwallet.customermgmt.slow_query".calls,
    "iwallet.customermgmt.slow_query".total_exec_time,
    "iwallet.customermgmt.slow_query".min_exec_time,
    "iwallet.customermgmt.slow_query".max_exec_time,
    "iwallet.customermgmt.slow_query".mean_exec_time
   FROM public."iwallet.customermgmt.slow_query"
  WHERE ("iwallet.customermgmt.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.customermgmt.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.customermgmt.table_size" AS
 SELECT pg_statio_user_tables.relname AS table_name,
    pg_size_pretty(pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Total Size",
    pg_size_pretty(pg_indexes_size((pg_statio_user_tables.relid)::regclass)) AS "Index Size",
    pg_size_pretty(pg_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Actual Size"
   FROM pg_statio_user_tables
  ORDER BY (pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) DESC;


--
-- Name: kycRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."kycRepository" (
    person_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    kyc_document character varying NOT NULL
);


--
-- Name: merchantRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."merchantRepository" (
    merchant_id character varying NOT NULL,
    merchant character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now()
);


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
    event character varying NOT NULL,
    published boolean DEFAULT false NOT NULL
);


--
-- Name: personPermissionRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."personPermissionRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    person_id character varying NOT NULL,
    "personPermission" character varying NOT NULL
);


--
-- Name: personRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."personRepository" (
    program_mngr_id character varying NOT NULL,
    broker_id character varying DEFAULT 'na'::character varying NOT NULL,
    cif_number character varying NOT NULL,
    person_id character varying NOT NULL,
    group_id character varying NOT NULL,
    mobile_number text NOT NULL,
    sk1 character varying NOT NULL,
    sk2 character varying NOT NULL,
    sk3 character varying NOT NULL,
    sk4 character varying NOT NULL,
    sk5 character varying NOT NULL,
    sk6 character varying NOT NULL,
    sk7 character varying NOT NULL,
    person character varying NOT NULL,
    sk8 character varying DEFAULT 'na'::character varying,
    createdat timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: programManagerCustomFieldRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."programManagerCustomFieldRepository" (
    program_mngr_id character varying NOT NULL,
    custom_field_id character varying NOT NULL,
    custom_field character varying NOT NULL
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
-- Name: bankdetails bankdetails_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bankdetails
    ADD CONSTRAINT bankdetails_pkey PRIMARY KEY (bank_details_id);


--
-- Name: customFieldRepository customFieldRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."customFieldRepository"
    ADD CONSTRAINT "customFieldRepository_pkey" PRIMARY KEY (custom_field_id);


--
-- Name: customerRepository customerRepository_customer_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."customerRepository"
    ADD CONSTRAINT "customerRepository_customer_id_key" UNIQUE (customer_id);


--
-- Name: customerRepository customerRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."customerRepository"
    ADD CONSTRAINT "customerRepository_pkey" PRIMARY KEY (cif_number);


--
-- Name: deviceRepository deviceRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."deviceRepository"
    ADD CONSTRAINT "deviceRepository_pkey" PRIMARY KEY (program_mngr_id, person_id);


--
-- Name: domainConfigurationRepository domainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."domainConfigurationRepository"
    ADD CONSTRAINT "domainConfigurationRepository_pkey" PRIMARY KEY (domain_configuration_id);


--
-- Name: groupDomainConfigurationRepository groupDomainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."groupDomainConfigurationRepository"
    ADD CONSTRAINT "groupDomainConfigurationRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);


--
-- Name: groupPermissionRepository groupPermissionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."groupPermissionRepository"
    ADD CONSTRAINT "groupPermissionRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);


--
-- Name: groupRepository groupRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."groupRepository"
    ADD CONSTRAINT "groupRepository_pkey" PRIMARY KEY (group_id, program_mngr_id);


--
-- Name: kycRepository kycRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."kycRepository"
    ADD CONSTRAINT "kycRepository_pkey" PRIMARY KEY (person_id, program_mngr_id);


--
-- Name: merchantRepository merchantRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."merchantRepository"
    ADD CONSTRAINT "merchantRepository_pkey" PRIMARY KEY (merchant_id);


--
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: personPermissionRepository personPermissionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."personPermissionRepository"
    ADD CONSTRAINT "personPermissionRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, person_id);


--
-- Name: personRepository personRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."personRepository"
    ADD CONSTRAINT "personRepository_pkey" PRIMARY KEY (person_id, program_mngr_id);


--
-- Name: programManagerCustomFieldRepository programManagerCustomFieldRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."programManagerCustomFieldRepository"
    ADD CONSTRAINT "programManagerCustomFieldRepository_pkey" PRIMARY KEY (custom_field_id, program_mngr_id);


--
-- Name: programMngrDomainConfigurationRepository programMngrDomainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."programMngrDomainConfigurationRepository"
    ADD CONSTRAINT "programMngrDomainConfigurationRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: deviceRepository uq_device_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."deviceRepository"
    ADD CONSTRAINT uq_device_id UNIQUE (device_id);


--
-- Name: idx_device_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_id ON public."deviceRepository" USING btree (device_id) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_device_person_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_person_id ON public."deviceRepository" USING btree (person_id) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_device_program_manager; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_program_manager ON public."deviceRepository" USING btree (program_mngr_id) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_mobile_number; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mobile_number ON public."personRepository" USING btree (mobile_number) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_program_mngr_id_cif_number; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_program_mngr_id_cif_number ON public."personRepository" USING btree (program_mngr_id, cif_number) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_program_mngr_id_group_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_program_mngr_id_group_id ON public."personRepository" USING btree (program_mngr_id, group_id);


--
-- Name: idx_program_person; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_program_person ON public."deviceRepository" USING btree (program_mngr_id, person_id) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk1; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk1 ON public."personRepository" USING btree (sk1) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk2; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk2 ON public."personRepository" USING btree (sk2) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk3; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk3 ON public."personRepository" USING btree (sk3) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk4; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk4 ON public."personRepository" USING btree (sk4) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk5; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk5 ON public."personRepository" USING btree (sk5) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk6; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk6 ON public."personRepository" USING btree (sk6) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk7; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk7 ON public."personRepository" USING btree (sk7) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_sk8; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sk8 ON public."personRepository" USING btree (sk8) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."applicationExceptionRepository" TO customermgmt;


--
-- Name: TABLE bankdetails; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.bankdetails TO customermgmt;


--
-- Name: TABLE "customFieldRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customFieldRepository" TO customermgmt;


--
-- Name: TABLE "customerRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerRepository" TO customermgmt;


--
-- Name: TABLE "deviceRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."deviceRepository" TO customermgmt;


--
-- Name: TABLE "domainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."domainConfigurationRepository" TO customermgmt;


--
-- Name: TABLE "groupDomainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."groupDomainConfigurationRepository" TO customermgmt;


--
-- Name: TABLE "groupPermissionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."groupPermissionRepository" TO customermgmt;


--
-- Name: TABLE "groupRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."groupRepository" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.db_connection" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.db_size" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.index_info" TO customermgmt;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.slow_query" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.insert_query" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.select_query" TO customermgmt;


--
-- Name: TABLE "iwallet.customermgmt.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.customermgmt.table_size" TO customermgmt;


--
-- Name: TABLE "kycRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."kycRepository" TO customermgmt;


--
-- Name: TABLE "merchantRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."merchantRepository" TO customermgmt;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."notificationRepository" TO customermgmt;


--
-- Name: TABLE "personPermissionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."personPermissionRepository" TO customermgmt;


--
-- Name: TABLE "personRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."personRepository" TO customermgmt;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements_info TO customermgmt;


--
-- Name: TABLE "programManagerCustomFieldRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."programManagerCustomFieldRepository" TO customermgmt;


--
-- Name: TABLE "programMngrDomainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."programMngrDomainConfigurationRepository" TO customermgmt;


--
-- PostgreSQL database dump complete
--


