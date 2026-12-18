--
-- Pre-create all service roles before any database dumps run.
-- This file is named 00_* so it runs first (alphabetical order).
-- Dumps reference these roles in GRANT statements.
--

DO $$
BEGIN
  -- customermgmt
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'customermgmt') THEN
    CREATE USER "customermgmt";
  END IF;
  -- eventlogging
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'eventlogging') THEN
    CREATE USER "eventlogging";
  END IF;
  -- iam
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'iam') THEN
    CREATE USER "iam";
  END IF;
  -- programmngrmgmt (lowercased DB name)
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'programmngrmgmt') THEN
    CREATE USER "programmngrmgmt";
  END IF;
  -- programmngr (actual service username)
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'programmngr') THEN
    CREATE USER "programmngr";
  END IF;
  -- walletcompliance
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletcompliance') THEN
    CREATE USER "walletcompliance";
  END IF;
  -- walletcommission
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletcommission') THEN
    CREATE USER "walletcommission";
  END IF;
  -- walletmgmt
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletmgmt') THEN
    CREATE USER "walletmgmt";
  END IF;
  -- wallettransfer
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'wallettransfer') THEN
    CREATE USER "wallettransfer";
  END IF;
  -- wallettransfercbdc (lowercased DB name)
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'wallettransfercbdc') THEN
    CREATE USER "wallettransfercbdc";
  END IF;
  -- walletTransfer.cbdc (actual service username with dot)
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletTransfer.cbdc') THEN
    CREATE ROLE "walletTransfer.cbdc" LOGIN;
  END IF;
  -- walletinforetrieval
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletinforetrieval') THEN
    CREATE USER "walletinforetrieval";
  END IF;
  -- walletbanking
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'walletbanking') THEN
    CREATE USER "walletbanking";
  END IF;
END
$$;
