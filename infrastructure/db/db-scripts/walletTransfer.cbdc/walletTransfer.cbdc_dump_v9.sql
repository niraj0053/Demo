-- UTXO Ledger migration for walletTransfer.cbdc
-- v9: Add utxo table; remove ownership columns from tokenRepository

\connect "walletTransfer.cbdc"

-- ============================================================
-- 1. Alter tokenRepository: remove ownership columns, change PK
-- ============================================================

ALTER TABLE public."tokenRepository"
    DROP COLUMN IF EXISTS owner_id,
    DROP COLUMN IF EXISTS owner_type,
    DROP COLUMN IF EXISTS status;

-- Drop old composite primary key
ALTER TABLE public."tokenRepository"
    DROP CONSTRAINT IF EXISTS "tokenRepository_pkey";

-- New primary key on token_id alone
ALTER TABLE public."tokenRepository"
    ADD CONSTRAINT "tokenRepository_pkey" PRIMARY KEY (token_id);

-- Add registry-level lifecycle status
ALTER TABLE public."tokenRepository"
    ADD COLUMN IF NOT EXISTS token_status character varying NOT NULL DEFAULT 'ACTIVE';

-- ============================================================
-- 2. Create utxo table
-- ============================================================

CREATE TABLE IF NOT EXISTS public."utxo" (
    utxo_id         character varying(50)  NOT NULL,
    program_mngr_id character varying      NOT NULL,
    token_id        character varying(50)  NOT NULL,
    denomination    double precision       NOT NULL,
    owner_id        character varying      NOT NULL,
    owner_type      character varying      NOT NULL,
    status          character varying      NOT NULL,
    transfer_id     character varying(50),
    parent_utxo_id  character varying(50),
    created_at      timestamp without time zone NOT NULL,
    spent_at        timestamp without time zone,
    utxo            character varying      NOT NULL,
    CONSTRAINT utxo_pkey PRIMARY KEY (utxo_id),
    CONSTRAINT utxo_token_fk FOREIGN KEY (token_id)
        REFERENCES public."tokenRepository" (token_id)
);

-- ============================================================
-- 3. Indexes on utxo
-- ============================================================

-- Double-spend prevention: at most one UNSPENT or PENDING record per token
CREATE UNIQUE INDEX IF NOT EXISTS utxo_token_active_idx
    ON public."utxo" (token_id)
    WHERE status IN ('UNSPENT', 'PENDING');

-- Hot path: fetch spendable UTXOs by owner + denomination
CREATE INDEX IF NOT EXISTS utxo_owner_denom_idx
    ON public."utxo" (program_mngr_id, owner_id, owner_type, denomination)
    WHERE status = 'UNSPENT';

-- Audit: lineage chain traversal
CREATE INDEX IF NOT EXISTS utxo_lineage_idx
    ON public."utxo" (token_id, parent_utxo_id);

-- Compensation: find all PENDING UTXOs for a given transfer
CREATE INDEX IF NOT EXISTS utxo_transfer_pending_idx
    ON public."utxo" (transfer_id)
    WHERE status = 'PENDING';

-- ============================================================
-- 4. Grants
-- ============================================================

GRANT ALL ON TABLE public."utxo" TO "wallettransfercbdc";
GRANT ALL ON TABLE public."utxo" TO "walletTransfer.cbdc";
