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
-- Name: walletTransfer; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "walletTransfer" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';
DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'wallettransfer') THEN CREATE USER "wallettransfer"; END IF; END $$;


\connect "walletTransfer"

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
-- Name: CommissionDistribution; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."CommissionDistribution" (
    program_mngr_id character varying NOT NULL,
    transfer_id character varying NOT NULL,
    commission_distribution character varying NOT NULL
);


--
-- Name: applicationExceptionRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."applicationExceptionRepository" (
    defined_error_code character varying NOT NULL,
    error_code character varying NOT NULL,
    application_exception character varying NOT NULL
);


--
-- Name: customFieldRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."customFieldRepository" (
    program_mngr_id character varying NOT NULL,
    custom_field_id character varying NOT NULL,
    custom_field character varying NOT NULL
);


--
-- Name: iwallet.wallettransfer.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'walletTransfer'::name);


--
-- Name: iwallet.wallettransfer.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'walletTransfer'::name);


--
-- Name: iwallet.wallettransfer.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.wallettransfer.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.slow_query" AS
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
  WHERE ((pg_user.usename = 'wallettransfer'::name) AND (pg_database.datname = 'walletTransfer'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.wallettransfer.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.insert_query" AS
 SELECT "iwallet.wallettransfer.slow_query".usename,
    "iwallet.wallettransfer.slow_query".userid,
    "iwallet.wallettransfer.slow_query".datname,
    "iwallet.wallettransfer.slow_query".dbid,
    "iwallet.wallettransfer.slow_query".query,
    "iwallet.wallettransfer.slow_query".calls,
    "iwallet.wallettransfer.slow_query".total_exec_time,
    "iwallet.wallettransfer.slow_query".min_exec_time,
    "iwallet.wallettransfer.slow_query".max_exec_time,
    "iwallet.wallettransfer.slow_query".mean_exec_time
   FROM public."iwallet.wallettransfer.slow_query"
  WHERE ("iwallet.wallettransfer.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.wallettransfer.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.select_query" AS
 SELECT "iwallet.wallettransfer.slow_query".usename,
    "iwallet.wallettransfer.slow_query".userid,
    "iwallet.wallettransfer.slow_query".datname,
    "iwallet.wallettransfer.slow_query".dbid,
    "iwallet.wallettransfer.slow_query".query,
    "iwallet.wallettransfer.slow_query".calls,
    "iwallet.wallettransfer.slow_query".total_exec_time,
    "iwallet.wallettransfer.slow_query".min_exec_time,
    "iwallet.wallettransfer.slow_query".max_exec_time,
    "iwallet.wallettransfer.slow_query".mean_exec_time
   FROM public."iwallet.wallettransfer.slow_query"
  WHERE ("iwallet.wallettransfer.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.wallettransfer.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.wallettransfer.table_size" AS
 SELECT pg_statio_user_tables.relname AS table_name,
    pg_size_pretty(pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Total Size",
    pg_size_pretty(pg_indexes_size((pg_statio_user_tables.relid)::regclass)) AS "Index Size",
    pg_size_pretty(pg_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Actual Size"
   FROM pg_statio_user_tables
  ORDER BY (pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) DESC;


--
-- Name: merchantWalletRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."merchantWalletRepository" (
    program_mngr_id character varying NOT NULL,
    cif_number character varying NOT NULL,
    wallet_id character varying NOT NULL,
    wallet character varying NOT NULL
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
-- Name: poolAccountRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."poolAccountRepository" (
    pool_account_id character varying NOT NULL,
    pool_account_no bigint NOT NULL,
    pool_account character varying NOT NULL
);


--
-- Name: regularWalletRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."regularWalletRepository" (
    program_mngr_id character varying NOT NULL,
    cif_number character varying NOT NULL,
    wallet_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    wallet character varying NOT NULL,
    interoperable_wallet_id character varying,
    cross_pm_wallet_id character varying NOT NULL
);


--
-- Name: systemAccountRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."systemAccountRepository" (
    program_mngr_id character varying NOT NULL,
    system_account_id character varying NOT NULL,
    system_account character varying NOT NULL
);


--
-- Name: transferType; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."transferType" (
    transfer_type_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    group_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    transfer_type_name character varying NOT NULL,
    transfer_type character varying NOT NULL
);


--
-- Name: transfers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transfers (
    status character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    transfer character varying NOT NULL,
    transfer_id character varying NOT NULL,
    client_request_id character varying,
    correlation_id character varying(100)
);


--
-- Name: transfers_transfer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.transfers_transfer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: walletrepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.walletrepository (
    walletid character varying NOT NULL,
    cifnumber character varying NOT NULL,
    value character varying NOT NULL
);


--
-- Name: CommissionDistribution CommissionDistribution_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."CommissionDistribution"
    ADD CONSTRAINT "CommissionDistribution_pkey" PRIMARY KEY (program_mngr_id, transfer_id);


--
-- Name: applicationExceptionRepository applicationExceptionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionRepository"
    ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);


--
-- Name: customFieldRepository customFieldRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."customFieldRepository"
    ADD CONSTRAINT "customFieldRepository_pkey" PRIMARY KEY (custom_field_id, program_mngr_id);


--
-- Name: merchantWalletRepository merchantWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."merchantWalletRepository"
    ADD CONSTRAINT "merchantWalletRepository_pkey" PRIMARY KEY (wallet_id);


--
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: personRepository personRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."personRepository"
    ADD CONSTRAINT "personRepository_pkey" PRIMARY KEY (person_id, program_mngr_id);


--
-- Name: poolAccountRepository poolAccountRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."poolAccountRepository"
    ADD CONSTRAINT "poolAccountRepository_pkey" PRIMARY KEY (pool_account_id);


--
-- Name: poolAccountRepository poolAccountRepository_pool_account_no_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."poolAccountRepository"
    ADD CONSTRAINT "poolAccountRepository_pool_account_no_key" UNIQUE (pool_account_no);


--
-- Name: regularWalletRepository regularWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."regularWalletRepository"
    ADD CONSTRAINT "regularWalletRepository_pkey" PRIMARY KEY (program_mngr_id, wallet_id, tag_id);


--
-- Name: systemAccountRepository systemAccountRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."systemAccountRepository"
    ADD CONSTRAINT "systemAccountRepository_pkey" PRIMARY KEY (program_mngr_id, system_account_id);


--
-- Name: transferType transferType_name_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."transferType"
    ADD CONSTRAINT "transferType_name_unique" UNIQUE (transfer_type_name, tag_id, group_id, program_mngr_id);


--
-- Name: transferType transferType_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."transferType"
    ADD CONSTRAINT "transferType_pkey" PRIMARY KEY (transfer_type_id, tag_id, group_id, program_mngr_id);


--
-- Name: transfers transfers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transfers
    ADD CONSTRAINT transfers_pkey PRIMARY KEY (status, transfer_id);


--
-- Name: walletrepository walletrepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.walletrepository
    ADD CONSTRAINT walletrepository_pkey PRIMARY KEY (walletid);


--
-- Name: idx_mobile_number; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mobile_number ON public."personRepository" USING btree (mobile_number) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_program_mngr_id_cif_number; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_program_mngr_id_cif_number ON public."personRepository" USING btree (program_mngr_id, cif_number) WITH (fillfactor='100', deduplicate_items='true');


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
-- Name: TABLE "CommissionDistribution"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."CommissionDistribution" TO wallettransfer;


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."applicationExceptionRepository" TO wallettransfer;


--
-- Name: TABLE "customFieldRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customFieldRepository" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.db_connection" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.db_size" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.index_info" TO wallettransfer;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.slow_query" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.insert_query" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.select_query" TO wallettransfer;


--
-- Name: TABLE "iwallet.wallettransfer.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.wallettransfer.table_size" TO wallettransfer;


--
-- Name: TABLE "merchantWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."merchantWalletRepository" TO wallettransfer;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."notificationRepository" TO wallettransfer;


--
-- Name: TABLE "personRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."personRepository" TO customermgmt;
GRANT ALL ON TABLE public."personRepository" TO wallettransfer;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements_info TO wallettransfer;


--
-- Name: TABLE "poolAccountRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."poolAccountRepository" TO wallettransfer;


--
-- Name: TABLE "regularWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletRepository" TO wallettransfer;


--
-- Name: TABLE "systemAccountRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountRepository" TO wallettransfer;


--
-- Name: TABLE "transferType"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferType" TO wallettransfer;


--
-- Name: TABLE transfers; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.transfers TO wallettransfer;


--
-- Name: SEQUENCE transfers_transfer_id_seq; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON SEQUENCE public.transfers_transfer_id_seq TO wallettransfer;


--
-- Name: TABLE walletrepository; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.walletrepository TO wallettransfer;


--
-- PostgreSQL database dump complete
--


