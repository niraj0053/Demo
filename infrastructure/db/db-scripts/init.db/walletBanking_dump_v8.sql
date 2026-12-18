--
-- PostgreSQL database dump
--

-- Hand-authored (not pg_dump output): walletBanking had no database until the
-- decrypted-message store was added, so there was nothing to dump from. Follows the
-- same shape as walletCommission_dump_v8.sql.
--
-- Includes the notificationRepository outbox and dbz_publication, like the other services.
-- An earlier revision of this file omitted both, on the reasoning that walletBanking published
-- domain events straight to Kafka. That is not how it is deployed: .env sets
-- notification_sink=db, which makes NotificationPublisherConfig choose JDBCNotificationPublisher,
-- and debezium.connector.config/walletbanking.connector.json captures
-- public.notificationRepository. Without the table the first inbound bank message fails on
-- "relation notificationRepository does not exist", the @Transactional record-and-announce rolls
-- back, and no top-up can ever complete.
--
-- The published column is walletBanking's own: NotificationOutboxAckListener marks a row published
-- once the broker has acknowledged it, which no other service does yet, so no sibling dump has it.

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
-- Name: walletBanking; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "walletBanking" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';
DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletbanking') THEN CREATE USER "walletbanking"; END IF; END $$;


\connect "walletBanking"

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
-- Name: decryptedMessageRepository; Type: TABLE; Schema: public; Owner: -
--
-- One row per decrypted inbound bank notification. Append-only: the repository writes
-- ON CONFLICT DO NOTHING, so the first message recorded under an identity is never
-- overwritten - this row is the evidence of what the bank sent before a wallet was
-- credited, and a redelivery must not rewrite it.
--
--   program_mngr_id   - the program manager this deployment credits under
--   client_request_id - the bank's own header.msgId, sent on as walletTransfer's
--                       clientRequestId; the DecryptedMessage aggregate's identity and
--                       the key that makes a redelivery recognizable as a duplicate
--   decrypted_message - the decrypted plaintext, itself a JSON document, stored
--                       verbatim so it stays queryable via decrypted_message::jsonb
--                       (character varying matches every other JSON column in this
--                       codebase: commission_rule, transfer_type, custom_field, ...)
--   created_at        - when the message was recorded; set by the aggregate, not the
--                       database, so it reflects the domain's clock
--

CREATE TABLE public."decryptedMessageRepository" (
    program_mngr_id character varying NOT NULL,
    client_request_id character varying NOT NULL,
    decrypted_message character varying NOT NULL,
    created_at timestamp without time zone NOT NULL
);


--
-- Name: decryptedMessageRepository decrypted_message_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."decryptedMessageRepository"
    ADD CONSTRAINT decrypted_message_pkey PRIMARY KEY (program_mngr_id, client_request_id);


--
-- Name: withdrawRequestRepository; Type: TABLE; Schema: public; Owner: -
--
-- A customer's withdrawal from their wallet to their settlement bank account, and where it
-- has reached. Unlike decryptedMessageRepository, which is append-only evidence of what a
-- bank sent, this row is written before any funds are touched and then updated as the
-- withdrawal advances: INITIATED -> BLOCKED -> PAYOUT_ACKED -> SETTLED/FAILED.
--
-- Shaped the way every other aggregate in this codebase is stored: identity and the few
-- columns actually queried, plus the whole aggregate serialized in one column. The wallet
-- debited, the transfer type used, the account paid, the amount and the failure reason all
-- live inside withdraw_request rather than as separate columns - they are read back with the
-- aggregate and never queried on, and duplicating them would give two places to disagree.
--
--   withdraw_request_id - the aggregate's identity, generated here rather than by any bank
--   program_mngr_id     - the program manager this deployment withdraws under
--   payout_reference_id - the bank's own reference for the payout (DBS: transferRefId). The
--                         sole handle a later settlement confirmation has on this withdrawal,
--                         so it is a column purely to be looked up by. Null until the bank
--                         acknowledges.
--   status              - the lifecycle state, a column so non-terminal withdrawals can be
--                         found; see WithdrawStatus
--   withdraw_request    - the serialized aggregate (character varying, matching every other
--                         JSON column in this codebase: commission_rule, transfer_type, ...)
--   created_at          - set by the aggregate, not the database, so it reflects the domain's
--                         clock
--

CREATE TABLE public."withdrawRequestRepository" (
    withdraw_request_id character varying NOT NULL,
    program_mngr_id character varying NOT NULL,
    payout_reference_id character varying,
    status character varying NOT NULL,
    withdraw_request character varying NOT NULL,
    created_at timestamp without time zone NOT NULL
);


--
-- Name: withdrawRequestRepository withdraw_request_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."withdrawRequestRepository"
    ADD CONSTRAINT withdraw_request_pkey PRIMARY KEY (withdraw_request_id);


--
-- Name: withdraw_request_payout_reference_idx; Type: INDEX; Schema: public; Owner: -
--
-- Unique, not merely indexed. This is the key a settlement confirmation is correlated by, so
-- two withdrawals sharing a payout reference would make settlement ambiguous - the database
-- refuses that rather than letting the lookup pick one. Partial, because the reference is null
-- until the bank acknowledges and many rows legitimately have none.
--

CREATE UNIQUE INDEX withdraw_request_payout_reference_idx
    ON public."withdrawRequestRepository" (program_mngr_id, payout_reference_id)
    WHERE payout_reference_id IS NOT NULL;


--
-- Name: withdraw_request_status_idx; Type: INDEX; Schema: public; Owner: -
--
-- Reconciliation asks "which withdrawals are not terminal" - a withdrawal stuck in
-- PAYOUT_ACKED is holding a customer's funds blocked, and finding those is the question this
-- table exists to answer.
--

CREATE INDEX withdraw_request_status_idx
    ON public."withdrawRequestRepository" (program_mngr_id, status);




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
-- Name: notificationRepository notificationRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."notificationRepository"
    ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: notification_published_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX notification_published_idx
    ON public."notificationRepository" USING btree (published);


--
-- Name: dbz_publication; Type: PUBLICATION; Schema: -; Owner: -
--

CREATE PUBLICATION dbz_publication FOR ALL TABLES WITH (publish = 'insert, update, delete, truncate');


--
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: -
--

GRANT ALL ON SCHEMA public TO walletbanking;


--
-- Name: TABLE "decryptedMessageRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."decryptedMessageRepository" TO walletbanking;


--
-- Name: TABLE "withdrawRequestRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."withdrawRequestRepository" TO walletbanking;




--
-- Name: TABLE "notificationRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."notificationRepository" TO walletbanking;


--
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT ALL ON SEQUENCES  TO walletbanking;


--
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: -
--

ALTER DEFAULT PRIVILEGES FOR ROLE iwallet IN SCHEMA public GRANT ALL ON TABLES  TO walletbanking;


--
-- PostgreSQL database dump complete
--
