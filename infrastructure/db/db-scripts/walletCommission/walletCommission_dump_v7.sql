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
-- Name: walletCommission; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "walletCommission" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';
DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletcommission') THEN CREATE USER "walletcommission"; END IF; END $$;


\connect "walletCommission"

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
-- Name: commissionRule; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."commissionRule" (
    program_mngr_id character varying NOT NULL,
    commission_rule_id character varying NOT NULL,
    commission_name character varying NOT NULL,
    transfer_type_id character varying NOT NULL,
    commission_rule character varying NOT NULL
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
-- Name: commissionRule commission_rule_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."commissionRule"
    ADD CONSTRAINT commission_rule_pkey PRIMARY KEY (commission_rule_id, program_mngr_id);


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
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: -
--

GRANT ALL ON SCHEMA public TO walletcommission;


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."applicationExceptionRepository" TO walletcommission;
GRANT ALL ON TABLE public."applicationExceptionRepository" TO wallettransfer;


--
-- Name: TABLE "commissionRule"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."commissionRule" TO walletcommission;


--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."notificationRepository" TO walletcommission;
GRANT ALL ON TABLE public."notificationRepository" TO wallettransfer;


--
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT ALL ON SEQUENCES  TO walletcommission;


--
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT ALL ON TABLES  TO walletcommission;


--
-- PostgreSQL database dump complete
--


