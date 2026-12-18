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
-- Name: walletmgmt; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE walletmgmt WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\connect walletmgmt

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
-- Name: cbdcWalletMetaInfoRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."cbdcWalletMetaInfoRepository" (
    id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    metainfo character varying NOT NULL
);


--
-- Name: cbdcWalletRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."cbdcWalletRepository" (
    program_mngr_id character varying NOT NULL,
    cif_number character varying NOT NULL,
    interoperable_wallet_id character varying NOT NULL,
    wallet_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    cross_prm_wallet_id character varying NOT NULL,
    created_at timestamp without time zone NOT NULL,
    wallet character varying NOT NULL
);


--
-- Name: currencyRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."currencyRepository" (
    program_mngr_id character varying NOT NULL,
    currency_id character varying NOT NULL,
    currency character varying NOT NULL
);


--
-- Name: domainConfigurationRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."domainConfigurationRepository" (
    domain_configuration_id character varying NOT NULL,
    "domainConfiguration" character varying NOT NULL
);


--
-- Name: giftCardRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."giftCardRepository" (
    program_mngr_id character varying NOT NULL,
    gift_card_id character varying NOT NULL,
    gift_card character varying NOT NULL
);


--
-- Name: iwallet.walletmgmt.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'walletmgmt'::name);


--
-- Name: iwallet.walletmgmt.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'walletmgmt'::name);


--
-- Name: iwallet.walletmgmt.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.walletmgmt.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.slow_query" AS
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
  WHERE ((pg_user.usename = 'walletmgmt'::name) AND (pg_database.datname = 'walletmgmt'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.walletmgmt.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.insert_query" AS
 SELECT "iwallet.walletmgmt.slow_query".usename,
    "iwallet.walletmgmt.slow_query".userid,
    "iwallet.walletmgmt.slow_query".datname,
    "iwallet.walletmgmt.slow_query".dbid,
    "iwallet.walletmgmt.slow_query".query,
    "iwallet.walletmgmt.slow_query".calls,
    "iwallet.walletmgmt.slow_query".total_exec_time,
    "iwallet.walletmgmt.slow_query".min_exec_time,
    "iwallet.walletmgmt.slow_query".max_exec_time,
    "iwallet.walletmgmt.slow_query".mean_exec_time
   FROM public."iwallet.walletmgmt.slow_query"
  WHERE ("iwallet.walletmgmt.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.walletmgmt.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.select_query" AS
 SELECT "iwallet.walletmgmt.slow_query".usename,
    "iwallet.walletmgmt.slow_query".userid,
    "iwallet.walletmgmt.slow_query".datname,
    "iwallet.walletmgmt.slow_query".dbid,
    "iwallet.walletmgmt.slow_query".query,
    "iwallet.walletmgmt.slow_query".calls,
    "iwallet.walletmgmt.slow_query".total_exec_time,
    "iwallet.walletmgmt.slow_query".min_exec_time,
    "iwallet.walletmgmt.slow_query".max_exec_time,
    "iwallet.walletmgmt.slow_query".mean_exec_time
   FROM public."iwallet.walletmgmt.slow_query"
  WHERE ("iwallet.walletmgmt.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.walletmgmt.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletmgmt.table_size" AS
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
    wallet_id character varying NOT NULL,
    cif_number character varying NOT NULL,
    wallet character varying NOT NULL
);


--
-- Name: mtsWalletRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."mtsWalletRepository" (
    program_mngr_id character varying NOT NULL,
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
-- Name: regularWalletMetaInfoRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."regularWalletMetaInfoRepository" (
    id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    metainfo character varying NOT NULL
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
-- Name: tagRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."tagRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    tag character varying NOT NULL
);


--
-- Name: walletrepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.walletrepository (
    cifnumber character varying NOT NULL,
    walletid character varying NOT NULL,
    value character varying NOT NULL
);


--
-- Name: applicationExceptionRepository applicationExceptionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionRepository"
    ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);


--
-- Name: cbdcWalletMetaInfoRepository cbdcWalletMetaInfoRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."cbdcWalletMetaInfoRepository"
    ADD CONSTRAINT "cbdcWalletMetaInfoRepository_pkey" PRIMARY KEY (id, program_mngr_id);


--
-- Name: cbdcWalletRepository cbdcWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."cbdcWalletRepository"
    ADD CONSTRAINT "cbdcWalletRepository_pkey" PRIMARY KEY (wallet_id, tag_id, program_mngr_id);


--
-- Name: currencyRepository currencyRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."currencyRepository"
    ADD CONSTRAINT "currencyRepository_pkey" PRIMARY KEY (program_mngr_id, currency_id);


--
-- Name: domainConfigurationRepository domainConfigurationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."domainConfigurationRepository"
    ADD CONSTRAINT "domainConfigurationRepository_pkey" PRIMARY KEY (domain_configuration_id);


--
-- Name: giftCardRepository giftCard_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."giftCardRepository"
    ADD CONSTRAINT "giftCard_pkey" PRIMARY KEY (gift_card_id);


--
-- Name: merchantWalletRepository merchantWalletRepository_cif_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."merchantWalletRepository"
    ADD CONSTRAINT "merchantWalletRepository_cif_number_key" UNIQUE (cif_number);


--
-- Name: merchantWalletRepository merchantWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."merchantWalletRepository"
    ADD CONSTRAINT "merchantWalletRepository_pkey" PRIMARY KEY (wallet_id);


--
-- Name: mtsWalletRepository mtsWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."mtsWalletRepository"
    ADD CONSTRAINT "mtsWalletRepository_pkey" PRIMARY KEY (wallet_id);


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
-- Name: regularWalletMetaInfoRepository regularWalletMetaInfoRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."regularWalletMetaInfoRepository"
    ADD CONSTRAINT "regularWalletMetaInfoRepository_pkey" PRIMARY KEY (id, program_mngr_id);


--
-- Name: regularWalletRepository regularWalletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."regularWalletRepository"
    ADD CONSTRAINT "regularWalletRepository_pkey" PRIMARY KEY (wallet_id, tag_id, program_mngr_id);


--
-- Name: tagRepository tagRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."tagRepository"
    ADD CONSTRAINT "tagRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, tag_id);


--
-- Name: walletrepository walletrepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.walletrepository
    ADD CONSTRAINT walletrepository_pkey PRIMARY KEY (cifnumber);


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."applicationExceptionRepository" TO walletmgmt;


--
-- Name: TABLE "cbdcWalletMetaInfoRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."cbdcWalletMetaInfoRepository" TO walletmgmt;


--
-- Name: TABLE "cbdcWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."cbdcWalletRepository" TO walletmgmt;


--
-- Name: TABLE "currencyRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."currencyRepository" TO walletmgmt;


--
-- Name: TABLE "domainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."domainConfigurationRepository" TO walletmgmt;


--
-- Name: TABLE "giftCardRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."giftCardRepository" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.db_connection" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.db_size" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.index_info" TO walletmgmt;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.slow_query" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.insert_query" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.select_query" TO walletmgmt;


--
-- Name: TABLE "iwallet.walletmgmt.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletmgmt.table_size" TO walletmgmt;


--
-- Name: TABLE "merchantWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."merchantWalletRepository" TO walletmgmt;


--
-- Name: TABLE "mtsWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."mtsWalletRepository" TO walletmgmt;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."notificationRepository" TO walletmgmt;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements_info TO walletmgmt;


--
-- Name: TABLE "programMngrDomainConfigurationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."programMngrDomainConfigurationRepository" TO walletmgmt;


--
-- Name: TABLE "regularWalletMetaInfoRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."regularWalletMetaInfoRepository" TO walletmgmt;


--
-- Name: TABLE "regularWalletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."regularWalletRepository" TO walletmgmt;


--
-- Name: TABLE "tagRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."tagRepository" TO walletmgmt;


--
-- Name: TABLE walletrepository; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.walletrepository TO walletmgmt;


--
-- PostgreSQL database dump complete
--

