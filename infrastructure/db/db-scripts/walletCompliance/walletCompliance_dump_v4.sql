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
-- Name: walletCompliance; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "walletCompliance" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\connect "walletCompliance"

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
-- Name: fullKycGroupLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycGroupLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: fullKycIssuerLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycIssuerLimitsRepository" (
    issuer_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: fullKycIssuerWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycIssuerWalletVelocityRepository" (
    issuer_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: fullKycProgramMngrLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycProgramMngrLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: fullKycProgramMngrWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycProgramMngrWalletVelocityRepository" (
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: fullKycRegAuthLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycRegAuthLimitsRepository" (
    regulatory_authority_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: fullKycRegAuthRegulationsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycRegAuthRegulationsRepository" (
    regulatory_authority_id character varying NOT NULL,
    regulations character varying NOT NULL
);


--
-- Name: fullKycRegAuthWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycRegAuthWalletVelocityRepository" (
    regulatory_authority_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: fullKycTransferTypeAndTagWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycTransferTypeAndTagWalletVelocityRepository" (
    transfer_type_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    group_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: fullKycWalletTagLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."fullKycWalletTagLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    wallet_tag_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: giftCardProgramMngrLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."giftCardProgramMngrLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: giftCardRbiLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."giftCardRbiLimitsRepository" (
    rbi_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: giftCardVendorLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."giftCardVendorLimitsRepository" (
    "giftCardVendorLimitsRepository" character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: iwallet.walletcompliance.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'walletCompliance'::name);


--
-- Name: iwallet.walletcompliance.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'walletCompliance'::name);


--
-- Name: iwallet.walletcompliance.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.walletcompliance.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.slow_query" AS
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
  WHERE ((pg_user.usename = 'walletcompliance'::name) AND (pg_database.datname = 'walletCompliance'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.walletcompliance.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.insert_query" AS
 SELECT "iwallet.walletcompliance.slow_query".usename,
    "iwallet.walletcompliance.slow_query".userid,
    "iwallet.walletcompliance.slow_query".datname,
    "iwallet.walletcompliance.slow_query".dbid,
    "iwallet.walletcompliance.slow_query".query,
    "iwallet.walletcompliance.slow_query".calls,
    "iwallet.walletcompliance.slow_query".total_exec_time,
    "iwallet.walletcompliance.slow_query".min_exec_time,
    "iwallet.walletcompliance.slow_query".max_exec_time,
    "iwallet.walletcompliance.slow_query".mean_exec_time
   FROM public."iwallet.walletcompliance.slow_query"
  WHERE ("iwallet.walletcompliance.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.walletcompliance.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.select_query" AS
 SELECT "iwallet.walletcompliance.slow_query".usename,
    "iwallet.walletcompliance.slow_query".userid,
    "iwallet.walletcompliance.slow_query".datname,
    "iwallet.walletcompliance.slow_query".dbid,
    "iwallet.walletcompliance.slow_query".query,
    "iwallet.walletcompliance.slow_query".calls,
    "iwallet.walletcompliance.slow_query".total_exec_time,
    "iwallet.walletcompliance.slow_query".min_exec_time,
    "iwallet.walletcompliance.slow_query".max_exec_time,
    "iwallet.walletcompliance.slow_query".mean_exec_time
   FROM public."iwallet.walletcompliance.slow_query"
  WHERE ("iwallet.walletcompliance.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.walletcompliance.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.walletcompliance.table_size" AS
 SELECT pg_statio_user_tables.relname AS table_name,
    pg_size_pretty(pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Total Size",
    pg_size_pretty(pg_indexes_size((pg_statio_user_tables.relid)::regclass)) AS "Index Size",
    pg_size_pretty(pg_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Actual Size"
   FROM pg_statio_user_tables
  ORDER BY (pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) DESC;


--
-- Name: minimalKycGroupLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycGroupLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: minimalKycIssuerLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycIssuerLimitsRepository" (
    issuer_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: minimalKycIssuerWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycIssuerWalletVelocityRepository" (
    issuer_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: minimalKycProgramMngrLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycProgramMngrLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: minimalKycProgramMngrWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycProgramMngrWalletVelocityRepository" (
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: minimalKycRegAuthLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycRegAuthLimitsRepository" (
    regulatory_authority_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: minimalKycRegAuthWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycRegAuthWalletVelocityRepository" (
    regulatory_authority_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: minimalKycTransferTypeAndTagWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycTransferTypeAndTagWalletVelocityRepository" (
    transfer_type_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    group_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: minimalKycWalletTagLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."minimalKycWalletTagLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    wallet_tag_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: mtsProgramMngrLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."mtsProgramMngrLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: mtsRbiLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."mtsRbiLimitsRepository" (
    rbi_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: mtsVendorLimtsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."mtsVendorLimtsRepository" (
    vendor_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: noKycGroupLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycGroupLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: noKycIssuerLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycIssuerLimitsRepository" (
    issuer_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: noKycIssuerWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycIssuerWalletVelocityRepository" (
    issuer_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: noKycProgramMngrLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycProgramMngrLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: noKycProgramMngrWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycProgramMngrWalletVelocityRepository" (
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: noKycRegAuthLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycRegAuthLimitsRepository" (
    regulatory_authority_id character varying NOT NULL,
    limits character varying NOT NULL
);


--
-- Name: noKycRegAuthWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycRegAuthWalletVelocityRepository" (
    regulatory_authority_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: noKycTransferTypeAndTagWalletVelocityRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycTransferTypeAndTagWalletVelocityRepository" (
    transfer_type_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    group_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    wallet_velocity character varying NOT NULL
);


--
-- Name: noKycWalletTagLimitsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."noKycWalletTagLimitsRepository" (
    program_mngr_id character varying NOT NULL,
    group_id character varying NOT NULL,
    wallet_tag_id character varying NOT NULL,
    limits character varying NOT NULL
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
-- Name: applicationExceptionRepository applicationExceptionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionRepository"
    ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);


--
-- Name: fullKycGroupLimitsRepository fullKycGroupLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycGroupLimitsRepository"
    ADD CONSTRAINT "fullKycGroupLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);


--
-- Name: fullKycIssuerLimitsRepository fullKycIssuerLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycIssuerLimitsRepository"
    ADD CONSTRAINT "fullKycIssuerLimitsRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: fullKycIssuerWalletVelocityRepository fullKycIssuerWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycIssuerWalletVelocityRepository"
    ADD CONSTRAINT "fullKycIssuerWalletVelocityRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: fullKycProgramMngrLimitsRepository fullKycProgramMngrLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycProgramMngrLimitsRepository"
    ADD CONSTRAINT "fullKycProgramMngrLimitsRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: fullKycProgramMngrWalletVelocityRepository fullKycProgramMngrWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycProgramMngrWalletVelocityRepository"
    ADD CONSTRAINT "fullKycProgramMngrWalletVelocityRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: fullKycRegAuthLimitsRepository fullKycRegAuthLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycRegAuthLimitsRepository"
    ADD CONSTRAINT "fullKycRegAuthLimitsRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: fullKycRegAuthRegulationsRepository fullKycRegAuthRegulationsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycRegAuthRegulationsRepository"
    ADD CONSTRAINT "fullKycRegAuthRegulationsRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: fullKycRegAuthWalletVelocityRepository fullKycRegAuthWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycRegAuthWalletVelocityRepository"
    ADD CONSTRAINT "fullKycRegAuthWalletVelocityRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: fullKycTransferTypeAndTagWalletVelocityRepository fullKycTransferTypeAndTagWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycTransferTypeAndTagWalletVelocityRepository"
    ADD CONSTRAINT "fullKycTransferTypeAndTagWalletVelocityRepository_pkey" PRIMARY KEY (transfer_type_id, tag_id, group_id, program_mngr_id);


--
-- Name: fullKycWalletTagLimitsRepository fullKycWalletTagLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."fullKycWalletTagLimitsRepository"
    ADD CONSTRAINT "fullKycWalletTagLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, wallet_tag_id);


--
-- Name: giftCardProgramMngrLimitsRepository giftCardProgramMngrLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."giftCardProgramMngrLimitsRepository"
    ADD CONSTRAINT "giftCardProgramMngrLimitsRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: giftCardRbiLimitsRepository giftCardRbiLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."giftCardRbiLimitsRepository"
    ADD CONSTRAINT "giftCardRbiLimitsRepository_pkey" PRIMARY KEY (rbi_id);


--
-- Name: giftCardVendorLimitsRepository giftCardVendorLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."giftCardVendorLimitsRepository"
    ADD CONSTRAINT "giftCardVendorLimitsRepository_pkey" PRIMARY KEY ("giftCardVendorLimitsRepository");


--
-- Name: minimalKycGroupLimitsRepository minimalKycGroupLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycGroupLimitsRepository"
    ADD CONSTRAINT "minimalKycGroupLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);


--
-- Name: minimalKycIssuerLimitsRepository minimalKycIssuerLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycIssuerLimitsRepository"
    ADD CONSTRAINT "minimalKycIssuerLimitsRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: minimalKycIssuerWalletVelocityRepository minimalKycIssuerWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycIssuerWalletVelocityRepository"
    ADD CONSTRAINT "minimalKycIssuerWalletVelocityRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: minimalKycProgramMngrLimitsRepository minimalKycProgramMngrLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycProgramMngrLimitsRepository"
    ADD CONSTRAINT "minimalKycProgramMngrLimitsRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: minimalKycProgramMngrWalletVelocityRepository minimalKycProgramMngrWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycProgramMngrWalletVelocityRepository"
    ADD CONSTRAINT "minimalKycProgramMngrWalletVelocityRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: minimalKycRegAuthLimitsRepository minimalKycRegAuthLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycRegAuthLimitsRepository"
    ADD CONSTRAINT "minimalKycRegAuthLimitsRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: minimalKycRegAuthWalletVelocityRepository minimalKycRegAuthWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycRegAuthWalletVelocityRepository"
    ADD CONSTRAINT "minimalKycRegAuthWalletVelocityRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: minimalKycTransferTypeAndTagWalletVelocityRepository minimalKycTransferTypeAndTagWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycTransferTypeAndTagWalletVelocityRepository"
    ADD CONSTRAINT "minimalKycTransferTypeAndTagWalletVelocityRepository_pkey" PRIMARY KEY (transfer_type_id, tag_id, group_id, program_mngr_id);


--
-- Name: minimalKycWalletTagLimitsRepository minimalKycWalletTagLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."minimalKycWalletTagLimitsRepository"
    ADD CONSTRAINT "minimalKycWalletTagLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, wallet_tag_id);


--
-- Name: mtsProgramMngrLimitsRepository mtsProgramMngrLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."mtsProgramMngrLimitsRepository"
    ADD CONSTRAINT "mtsProgramMngrLimitsRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: mtsRbiLimitsRepository mtsRbiLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."mtsRbiLimitsRepository"
    ADD CONSTRAINT "mtsRbiLimitsRepository_pkey" PRIMARY KEY (rbi_id);


--
-- Name: mtsVendorLimtsRepository mtsVendorLimtsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."mtsVendorLimtsRepository"
    ADD CONSTRAINT "mtsVendorLimtsRepository_pkey" PRIMARY KEY (vendor_id);


--
-- Name: noKycGroupLimitsRepository noKycGroupLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycGroupLimitsRepository"
    ADD CONSTRAINT "noKycGroupLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);


--
-- Name: noKycIssuerLimitsRepository noKycIssuerLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycIssuerLimitsRepository"
    ADD CONSTRAINT "noKycIssuerLimitsRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: noKycIssuerWalletVelocityRepository noKycIssuerWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycIssuerWalletVelocityRepository"
    ADD CONSTRAINT "noKycIssuerWalletVelocityRepository_pkey" PRIMARY KEY (issuer_id);


--
-- Name: noKycProgramMngrLimitsRepository noKycProgramMngrLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycProgramMngrLimitsRepository"
    ADD CONSTRAINT "noKycProgramMngrLimitsRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: noKycProgramMngrWalletVelocityRepository noKycProgramMngrWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycProgramMngrWalletVelocityRepository"
    ADD CONSTRAINT "noKycProgramMngrWalletVelocityRepository_pkey" PRIMARY KEY (program_mngr_id);


--
-- Name: noKycRegAuthLimitsRepository noKycRegAuthLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycRegAuthLimitsRepository"
    ADD CONSTRAINT "noKycRegAuthLimitsRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: noKycRegAuthWalletVelocityRepository noKycRegAuthWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycRegAuthWalletVelocityRepository"
    ADD CONSTRAINT "noKycRegAuthWalletVelocityRepository_pkey" PRIMARY KEY (regulatory_authority_id);


--
-- Name: noKycTransferTypeAndTagWalletVelocityRepository noKycTransferTypeAndTagWalletVelocityRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycTransferTypeAndTagWalletVelocityRepository"
    ADD CONSTRAINT "noKycTransferTypeAndTagWalletVelocityRepository_pkey" PRIMARY KEY (transfer_type_id, tag_id, group_id, program_mngr_id);


--
-- Name: noKycWalletTagLimitsRepository noKycWalletTagLimitsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."noKycWalletTagLimitsRepository"
    ADD CONSTRAINT "noKycWalletTagLimitsRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, wallet_tag_id);


--
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."applicationExceptionRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycGroupLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycGroupLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycIssuerLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycIssuerLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycIssuerWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycIssuerWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycProgramMngrLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycProgramMngrLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycProgramMngrWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycProgramMngrWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycRegAuthLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycRegAuthLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycRegAuthRegulationsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycRegAuthRegulationsRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycRegAuthWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycRegAuthWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycTransferTypeAndTagWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycTransferTypeAndTagWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "fullKycWalletTagLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."fullKycWalletTagLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "giftCardProgramMngrLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."giftCardProgramMngrLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "giftCardRbiLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."giftCardRbiLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "giftCardVendorLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."giftCardVendorLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.db_connection" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.db_size" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.index_info" TO walletcompliance;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.slow_query" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.insert_query" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.select_query" TO walletcompliance;


--
-- Name: TABLE "iwallet.walletcompliance.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."iwallet.walletcompliance.table_size" TO walletcompliance;


--
-- Name: TABLE "minimalKycGroupLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycGroupLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycIssuerLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycIssuerLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycIssuerWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycIssuerWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycProgramMngrLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycProgramMngrLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycProgramMngrWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycProgramMngrWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycRegAuthLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycRegAuthLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycRegAuthWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycRegAuthWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycTransferTypeAndTagWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycTransferTypeAndTagWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "minimalKycWalletTagLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."minimalKycWalletTagLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "mtsProgramMngrLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."mtsProgramMngrLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "mtsRbiLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."mtsRbiLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "mtsVendorLimtsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."mtsVendorLimtsRepository" TO walletcompliance;


--
-- Name: TABLE "noKycGroupLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycGroupLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "noKycIssuerLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycIssuerLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "noKycIssuerWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycIssuerWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "noKycProgramMngrLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycProgramMngrLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "noKycProgramMngrWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycProgramMngrWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "noKycRegAuthLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycRegAuthLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "noKycRegAuthWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycRegAuthWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "noKycTransferTypeAndTagWalletVelocityRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycTransferTypeAndTagWalletVelocityRepository" TO walletcompliance;


--
-- Name: TABLE "noKycWalletTagLimitsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."noKycWalletTagLimitsRepository" TO walletcompliance;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."notificationRepository" TO walletcompliance;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements_info TO walletcompliance;


--
-- PostgreSQL database dump complete
--

