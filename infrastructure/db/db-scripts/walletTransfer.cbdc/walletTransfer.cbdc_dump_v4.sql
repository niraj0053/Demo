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
-- Name: walletTransfer.cbdc; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "walletTransfer.cbdc" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\connect "walletTransfer.cbdc"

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
-- Name: customFieldRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."customFieldRepository" (
    program_mngr_id character varying NOT NULL,
    custom_field_id character varying NOT NULL,
    custom_field character varying NOT NULL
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
-- Name: systemAccountRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."systemAccountRepository" (
    program_mngr_id character varying NOT NULL,
    system_account_id character varying NOT NULL,
    system_account character varying NOT NULL
);


--
-- Name: tokenRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."tokenRepository" (
    program_mngr_id character varying NOT NULL,
    owner_id character varying NOT NULL,
    owner_type character varying NOT NULL,
    token_id character varying NOT NULL,
    serial_number character varying NOT NULL,
    denomination double precision NOT NULL,
    signature character varying NOT NULL,
    token character varying NOT NULL
);


--
-- Name: transferType; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."transferType" (
    transfer_type_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    group_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    transfer_type character varying NOT NULL
);


--
-- Name: transfers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transfers (
    program_mngr_id character varying NOT NULL,
    status character varying NOT NULL,
    transfer_id character varying NOT NULL,
    created_at timestamp without time zone,
    transfer character varying NOT NULL
);


--
-- Name: walletRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletRepository" (
    program_mngr_id character varying NOT NULL,
    cif_number character varying NOT NULL,
    wallet_id character varying NOT NULL,
    tag_id character varying NOT NULL,
    cross_pm_wallet_id character varying NOT NULL,
    wallet character varying NOT NULL
);


--
-- Name: customFieldRepository customFieldRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."customFieldRepository"
    ADD CONSTRAINT "customFieldRepository_pkey" PRIMARY KEY (custom_field_id, program_mngr_id);


--
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: systemAccountRepository systemAccountRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."systemAccountRepository"
    ADD CONSTRAINT "systemAccountRepository_pkey" PRIMARY KEY (program_mngr_id, system_account_id);


--
-- Name: tokenRepository tokenrepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."tokenRepository"
    ADD CONSTRAINT tokenrepository_pkey PRIMARY KEY (token_id);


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
-- Name: walletRepository walletRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."walletRepository"
    ADD CONSTRAINT "walletRepository_pkey" PRIMARY KEY (program_mngr_id, wallet_id, tag_id);


--
-- Name: idx_token_owner_lookup; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_token_owner_lookup ON public."tokenRepository" USING btree (program_mngr_id, owner_id, owner_type, denomination);


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: -
--

GRANT USAGE ON SCHEMA public TO "walletTransfer.cbdc";


--
-- Name: TABLE "customFieldRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."customFieldRepository" TO "walletTransfer.cbdc";


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."notificationRepository" TO "walletTransfer.cbdc";


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements TO "walletTransfer.cbdc";


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.pg_stat_statements_info TO "walletTransfer.cbdc";


--
-- Name: TABLE "systemAccountRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."systemAccountRepository" TO "walletTransfer.cbdc";


--
-- Name: TABLE "tokenRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."tokenRepository" TO "walletTransfer.cbdc";


--
-- Name: TABLE "transferType"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."transferType" TO "walletTransfer.cbdc";


--
-- Name: TABLE transfers; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public.transfers TO "walletTransfer.cbdc";


--
-- Name: TABLE "walletRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,UPDATE ON TABLE public."walletRepository" TO "walletTransfer.cbdc";


--
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT ALL ON SEQUENCES TO "walletTransfer.cbdc";


--
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT SELECT,INSERT,UPDATE ON TABLES TO "walletTransfer.cbdc";


--
-- PostgreSQL database dump complete
--

