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
-- Name: eventLogging; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE "eventLogging" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';
DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'eventlogging') THEN CREATE USER "eventlogging"; END IF; END $$;


\connect "eventLogging"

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
-- Name: DomainEventExists(text, text, text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."DomainEventExists"("domainEvent" text, "programManagerId" text, "groupId" text) RETURNS TABLE(isexists boolean)
    LANGUAGE plpgsql
    AS $$
declare

begin
	if (EXISTS(select * from "customerMgmtEventsRepository" where event_type = "domainEvent") = true) then

		isExists := EXISTS(select * from "customerMgmtEventsRepository" where
				event_type = "domainEvent"
				AND event_payload #>> '{programManagerId,id}' = "programManagerId" AND
		 		event_payload #>> '{groupId,id}' = "groupId");
	else

		isExists := false;

	end if;

	return next;
end;
$$;


--
-- Name: customerMgmt.group.KycDomainConfig(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."customerMgmt.group.KycDomainConfig"() RETURNS TABLE("programManagerId" text, "groupId" text, config text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	groupId text;
	kycConfigChangeEvent text;
	kycConfigAddedEvent text;
	configChangedExists bool;
begin
	kycConfigChangeEvent = 'com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainKycConfigChanged';
	kycConfigAddedEvent = 'com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigAdded';

	for aRow in (select * from "customerMgmtGroup")
	loop
		programManager = aRow."programManagerId";
		groupId = aRow."groupId";


		configChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'GroupDomainKycConfigChanged')
			from "customerMgmtEventsRepository");

		if (configChangedExists = true) then

			if (EXISTS(select * from "customerMgmtEventsRepository" where
			event_type = kycConfigChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManager AND
		 	event_payload #>> '{groupId,id}' = groupId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
				 	event_payload #>> '{groupId,id}',
    				event_payload #>> '{kycConfiguration}' AS "kycConfiguration",
					occurred_on as "latestUpdate"
   				FROM "customerMgmtEventsRepository"
  				WHERE
				event_type = kycConfigChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManager AND
		 		event_payload #>> '{groupId,id}' = groupId order by occurred_on desc LIMIT 1;

			else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{groupId,id}',
			event_payload #>> '{kycConfiguration}' AS "kycConfiguration",
			 occurred_on as "latestUpdate"
   		 	FROM "customerMgmtEventsRepository"
  		 	WHERE
		 	event_type = kycConfigAddedEvent
		 	AND event_payload #>> '{programManagerId,id}' = programManager AND
		 	event_payload #>> '{groupId,id}' = groupId;

			end if;
		else

		 RETURN QUERY
		 SELECT
		  	event_payload #>> '{programManagerId,id}',
			event_payload #>> '{groupId,id}',
			event_payload #>> '{kycConfiguration}' AS "kycConfiguration",
			occurred_on as "latestUpdate"
   		 FROM "customerMgmtEventsRepository"
  		 WHERE
		 event_type = kycConfigAddedEvent;

		end if;

	end loop;

end;
$$;


--
-- Name: customerMgmtDomainEventExists(text, text, text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."customerMgmtDomainEventExists"("domainEvent" text, "programManagerId" text, "groupId" text) RETURNS TABLE(isexists boolean)
    LANGUAGE plpgsql
    AS $$
declare

begin
	if ("domainEvent" = '') then
	raise exception 'DOMAIN_EVENT_REQUIRED';
	end if;

	if (EXISTS(select * from "customerMgmtEventsRepository" where event_type = "domainEvent") = true) then

		if (("programManagerId" <> '') and ("groupId" = '')) then
		raise notice '1';
			isExists := EXISTS(select * from "customerMgmtEventsRepository" where
					event_type = "domainEvent"
					AND event_payload #>> '{programManagerId,id}' = "programManagerId");

		elsif (("programManagerId" <> '') and ("groupId" <> '')) then
		raise notice '2';
			isExists := EXISTS(select * from "customerMgmtEventsRepository" where
					event_type = "domainEvent"
					AND event_payload #>> '{programManagerId,id}' = "programManagerId" AND
					event_payload #>> '{groupId, id}' = "groupId");

		elsif (("programManagerId" = '') and ("groupId" = '')) then
		raise notice '3';
			isExists := true;

		else
		raise notice '4';
			raise exception 'PM_ID_REQUIRED.';

		end if;

	else

		isExists := false;

	end if;

	return next;
end;
$$;


--
-- Name: regularWalletTotalCrDb(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."regularWalletTotalCrDb"() RETURNS TABLE(program_manager text, total integer)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		creditEntryExists = EXISTS(select 1 from "regularWalletCreditCount"
						  where "programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "regularWalletDebitCount"
						  where "programManager"=programManager);

		if ((creditEntryExists = false) and (debitEntryExists = false)) then
			total := 0;
		elsif ((creditEntryExists = true) and (debitEntryExists = false)) then
			total := (select coalesce(credits, 0) from "regularWalletCreditCount"
		 	where "programManager"=programManager);
		elsif ((creditEntryExists = false) and (debitEntryExists = true)) then
			total := (select coalesce(debits, 0) from "regularWalletDebitCount"
		 	where "programManager"=programManager);
		elsif ((creditEntryExists = true) and (debitEntryExists = true)) then
			total :=
			(select coalesce(credits, 0) from "regularWalletCreditCount"
		 	where "programManager"=programManager)
			+
			(select coalesce(debits, 0) from "regularWalletDebitCount"
		 	where "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: systemAccountNetAvailableAmount(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."systemAccountNetAvailableAmount"() RETURNS TABLE(program_manager text, available_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		creditEntryExists = EXISTS(select 1 from "systemAccountCreditedAvailableAmtEach"
						  where "programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "systemAccountDebitedAvailableAmtEach"
						  where "programManager"=programManager);

		if ((creditEntryExists = false) and (debitEntryExists = false)) then
			available_amount := 0.0;
		else
			available_amount :=
			(select coalesce(sum(amount), 0) from "systemAccountCreditedAvailableAmtEach"
		 	where "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountDebitedAvailableAmtEach"
		 	where "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: systemAccountNetAvailableAmountEach(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."systemAccountNetAvailableAmountEach"() RETURNS TABLE(program_manager text, system_account text, amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	sysAccount text;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
	netAvailableAmt float;

begin

	for aRow in (select "systemAccount", "programManager" from "systemAccountUnderProgramMngr")
	loop
		sysAccount = aRow."systemAccount";
		programManager = aRow."programManager";

		creditEntryExists = EXISTS(select 1 from "systemAccountCreditedAvailableAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "systemAccountDebitedAvailableAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);


		if creditEntryExists AND debitEntryExists then
			raise notice '% credit/debit entry present', sysAccount;

			return query
			select db."programManager", db."systemAccount", cr.amount-db.amount
			from "systemAccountDebitedAvailableAmtEach" db
			inner join "systemAccountCreditedAvailableAmtEach" cr
			on db."systemAccount"=cr."systemAccount"
			inner join "systemAccountCreditedAvailableAmtEach" cr1
			on db."programManager"=cr1."programManager";


		elseif ((creditEntryExists) AND (debitEntryExists = false)) then
			raise notice '% credit entry present', sysAccount;

			return query
			select cr."programManager", cr."systemAccount", cr.amount
			from "systemAccountCreditedAvailableAmtEach" cr
			where cr."systemAccount"=sysAccount and cr."programManager"=programManager;

		elseif ((creditEntryExists = false) AND (debitEntryExists)) then
			raise notice '% debit entry present', sysAccount;

			return query
			select db."programManager" , db."systemAccount", -1*db.amount
			from "systemAccountDebitedAvailableAmtEach" db
			where db."systemAccount"=sysAccount and db."programManager"=programManager;


		elseif ((creditEntryExists = false) AND (debitEntryExists = false)) then
			raise notice '% no entry found', sysAccount;
			raise notice '% program manager', programManager;

			program_manager := programManager;
			system_account := sysAccount;
			amount := 0.0;
			return next;



		end if;

	end loop;


end;
$$;


--
-- Name: systemAccountTotalCrDb(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."systemAccountTotalCrDb"() RETURNS TABLE(program_manager text, total integer)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		creditEntryExists = EXISTS(select 1 from "systemAccountCreditCount"
						  where "programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "systemAccountDebitCount"
						  where "programManager"=programManager);

		if ((creditEntryExists = false) and (debitEntryExists = false)) then
			total := 0;
		elsif ((creditEntryExists = false) and (debitEntryExists = true)) then
			total := (select coalesce(count, 0) from "systemAccountDebitCount"
		 	where "programManager"=programManager);

		elsif ((creditEntryExists = true) and (debitEntryExists = false)) then
			total := (select coalesce(count, 0) from "systemAccountCreditCount"
		 	where "programManager"=programManager);
		elsif ((creditEntryExists = true) and (debitEntryExists = true)) then
			total :=
			(select coalesce(count, 0) from "systemAccountCreditCount"
		 	where "programManager"=programManager)
			+
			(select coalesce(count, 0) from "systemAccountDebitCount"
		 	where "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: systemAccountTotalCrDbEach(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."systemAccountTotalCrDbEach"() RETURNS TABLE(program_manager text, system_account text, total integer)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	systemAccount text;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
begin

	for aRow in (select "programManager", "systemAccount" from "systemAccountUnderProgramMngr")
	loop

		programManager = aRow."programManager";
		systemAccount = aRow."systemAccount";

		system_account := systemAccount;
		program_manager := programManager;

		creditEntryExists = EXISTS(select 1 from "systemAccountCreditCountEach"
						  where "programManager"=programManager and "systemAccount"=systemAccount);

		debitEntryExists = EXISTS(select 1 from "systemAccountDebitCountEach"
						  where "programManager"=programManager and "systemAccount"=systemAccount);

		if ((creditEntryExists = false) and (debitEntryExists = false)) then
			total := 0;
		elsif ((creditEntryExists = true) and (debitEntryExists = false)) then
			total := (select coalesce(count, 0) from "systemAccountCreditCountEach"
		 	where "programManager"=programManager and "systemAccount"=systemAccount);
		elsif ((creditEntryExists = false) and (debitEntryExists = true)) then
			total := (select coalesce(count, 0) from "systemAccountDebitCountEach"
		 	where "programManager"=programManager and "systemAccount"=systemAccount);
		elsif ((creditEntryExists = true) and (debitEntryExists = true)) then
			total :=
			(select coalesce(count, 0) from "systemAccountCreditCountEach"
		 	where "programManager"=programManager and "systemAccount"=systemAccount)
			+
			(select coalesce(count, 0) from "systemAccountDebitCountEach"
		 	where "programManager"=programManager and "systemAccount"=systemAccount);

		end if;
		return next;

	end loop;


end;
$$;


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


--
-- Name: walletCompliance.walletTag.fullKyc.balanceLimits(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletCompliance.walletTag.fullKyc.balanceLimits"() RETURNS TABLE("programManagerId" text, "groupId" text, "tagId" text, "balanceLimit" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	groupId text;
	tagId text;
	balanceLimitChangeEvent text;
	balanceLimitAddedEvent text;
	limitChangedExists bool;
begin
	balanceLimitChangeEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.WalletTagLimits.FullKycWalletTagBalanceLimitChanged';
	balanceLimitAddedEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.WalletTagLimits.FullKycWalletTagLimitsInitialised';

	limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, '.*WalletTagBalanceLimitChanged')
			from "walletComplianceEventsRepository");

	if (limitChangedExists = false) then
			raise notice 'here222';
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{groupId,id}',
			event_payload #>> '{tagId,id}',
			event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 occurred_on as "latestUpdate"
   		 	FROM "walletComplianceEventsRepository"
  		 	WHERE
		 	event_type = balanceLimitAddedEvent
		 	order by occurred_on desc;
	else
		for aRow in (select * from "walletTags")
		loop
			programManagerId = aRow."programManagerId";
			groupId = aRow."groupId";
			tagId = aRow."tagId";

			if (EXISTS(select * from "walletComplianceEventsRepository" where
			event_type = balanceLimitChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId
			AND event_payload #>> '{groupId,id}' = groupId
			AND event_payload #>> '{tagId,id}' = tagId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
				 	event_payload #>> '{groupId,id}',
					event_payload #>> '{tagId,id}',
    				event_payload #>> '{balanceLimit}' AS "balanceLimit",
					occurred_on as "latestUpdate"
   				FROM "walletComplianceEventsRepository"
  				WHERE
				event_type = balanceLimitChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{groupId,id}',
				event_payload #>> '{tagId,id}',
				event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletComplianceEventsRepository"
  		 		WHERE
		 		event_type = balanceLimitAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc;

			end if;
		end loop;
	end if;


end;
$$;


--
-- Name: walletCompliance.walletTag.minimalKyc.balanceLimits(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletCompliance.walletTag.minimalKyc.balanceLimits"() RETURNS TABLE("programManagerId" text, "groupId" text, "tagId" text, "balanceLimit" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	groupId text;
	tagId text;
	balanceLimitChangeEvent text;
	balanceLimitAddedEvent text;
	limitChangedExists bool;
begin
	balanceLimitChangeEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.WalletTagLimits.MinimalKycWalletTagBalanceLimitChanged';
	balanceLimitAddedEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.WalletTagLimits.MinimalKycWalletTagLimitsInitialised';

	limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, '.*WalletTagBalanceLimitChanged')
			from "walletComplianceEventsRepository");

	if (limitChangedExists = false) then
			raise notice 'here222';
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{groupId,id}',
			event_payload #>> '{tagId,id}',
			event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 occurred_on as "latestUpdate"
   		 	FROM "walletComplianceEventsRepository"
  		 	WHERE
		 	event_type = balanceLimitAddedEvent
		 	order by occurred_on desc;
	else
		for aRow in (select * from "walletTags")
		loop
			programManagerId = aRow."programManagerId";
			groupId = aRow."groupId";
			tagId = aRow."tagId";

			if (EXISTS(select * from "walletComplianceEventsRepository" where
			event_type = balanceLimitChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId
			AND event_payload #>> '{groupId,id}' = groupId
			AND event_payload #>> '{tagId,id}' = tagId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
				 	event_payload #>> '{groupId,id}',
					event_payload #>> '{tagId,id}',
    				event_payload #>> '{balanceLimit}' AS "balanceLimit",
					occurred_on as "latestUpdate"
   				FROM "walletComplianceEventsRepository"
  				WHERE
				event_type = balanceLimitChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{groupId,id}',
				event_payload #>> '{tagId,id}',
				event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletComplianceEventsRepository"
  		 		WHERE
		 		event_type = balanceLimitAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc;

			end if;
		end loop;
	end if;

end;
$$;


--
-- Name: walletCompliance.walletTag.noKyc.balanceLimits(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletCompliance.walletTag.noKyc.balanceLimits"() RETURNS TABLE("programManagerId" text, "groupId" text, "tagId" text, "balanceLimit" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	groupId text;
	tagId text;
	balanceLimitChangeEvent text;
	balanceLimitAddedEvent text;
	limitChangedExists bool;
begin
	balanceLimitChangeEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.WalletTagLimits.NoKycWalletTagBalanceLimitChanged';
	balanceLimitAddedEvent = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.WalletTagLimits.NoKycWalletTagLimitsInitialised';

	limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, '.*WalletTagBalanceLimitChanged')
			from "walletComplianceEventsRepository");

	if (limitChangedExists = false) then
			raise notice 'here222';
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{groupId,id}',
			event_payload #>> '{tagId,id}',
			event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 occurred_on as "latestUpdate"
   		 	FROM "walletComplianceEventsRepository"
  		 	WHERE
		 	event_type = balanceLimitAddedEvent
		 	order by occurred_on desc;
	else
		for aRow in (select * from "walletTags")
		loop
			programManagerId = aRow."programManagerId";
			groupId = aRow."groupId";
			tagId = aRow."tagId";

			if (EXISTS(select * from "walletComplianceEventsRepository" where
			event_type = balanceLimitChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId
			AND event_payload #>> '{groupId,id}' = groupId
			AND event_payload #>> '{tagId,id}' = tagId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
				 	event_payload #>> '{groupId,id}',
					event_payload #>> '{tagId,id}',
    				event_payload #>> '{balanceLimit}' AS "balanceLimit",
					occurred_on as "latestUpdate"
   				FROM "walletComplianceEventsRepository"
  				WHERE
				event_type = balanceLimitChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{groupId,id}',
				event_payload #>> '{tagId,id}',
				event_payload #>> '{balanceLimit}' AS "balanceLimit",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletComplianceEventsRepository"
  		 		WHERE
		 		event_type = balanceLimitAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				AND event_payload #>> '{groupId,id}' = groupId
				AND event_payload #>> '{tagId,id}' = tagId order by occurred_on desc;

			end if;
		end loop;
	end if;

end;
$$;


--
-- Name: walletMgmt.programManager.walletDomainConfig(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletMgmt.programManager.walletDomainConfig"() RETURNS TABLE("programManagerId" text, "walletConfig" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	walletConfigChangeEvent text;
	domainConfigAddedEvent text;
	configChangedExists bool;
begin
	walletConfigChangeEvent = 'com.integra.walletmgmt.domain.model.DomainConfiguration.ProgramManagerConfiguration.ProgramMngrDomainWalletConfigChanged';
	domainConfigAddedEvent = 'com.integra.walletmgmt.domain.model.DomainConfiguration.ProgramManagerConfiguration.ProgramMngrDomainConfigAdded';

	for aRow in (select * from "programManagers")
	loop
		programManager = aRow."name";

		configChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'ProgramMngrDomainWalletConfigChanged')
			from "walletMgmtEventsRepository");

		if (configChangedExists = true) then

			if (EXISTS(select * from "walletMgmtEventsRepository" where
			event_type = walletConfigChangeEvent
			AND event_payload #>> '{programMngrId,id}' = programManager) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programMngrId,id}',
    				event_payload #>> '{walletConfiguration}' AS "kycConfiguration",
					occurred_on as "latestUpdate"
   				FROM "walletMgmtEventsRepository"
  				WHERE
				event_type = walletConfigChangeEvent
				AND
				event_payload #>> '{programMngrId,id}' = programManager order by occurred_on desc LIMIT 1;

			else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programMngrId,id}',
			event_payload #>> '{walletConfiguration}' AS "kycConfiguration",
			 occurred_on as "latestUpdate"
   		 	FROM "walletMgmtEventsRepository"
  		 	WHERE
		 	event_type = domainConfigAddedEvent
		 	AND event_payload #>> '{programMngrId,id}' = programManager;

			end if;
		else

		 RETURN QUERY
		 SELECT
		  	event_payload #>> '{programMngrId,id}',
			event_payload #>> '{walletConfiguration}' AS "kycConfiguration",
			occurred_on as "latestUpdate"
   		 FROM "walletMgmtEventsRepository"
  		 WHERE
		 event_type = domainConfigAddedEvent;

		end if;

	end loop;

end;
$$;


--
-- Name: walletMgmt.walletMetaInfo..walletId.prefix(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletMgmt.walletMetaInfo..walletId.prefix"() RETURNS TABLE("programManagerId" text, "walletIdPrefix" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	walletIdPrefixChangeEvent text;
	walletIdMetaInfoAddedEvent text;
	limitChangedExists bool;
begin
	walletIdPrefixChangeEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletIdPerfixChanged';
	walletIdMetaInfoAddedEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletMetaInfoInitialised';

	for aRow in (select * from "programManagers")
	loop
		programManagerId = aRow."name";

		limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'RegularWalletIdPerfixChanged')
			from "walletMgmtEventsRepository");

		if (limitChangedExists = true) then

			if (EXISTS(select * from "walletMgmtEventsRepository" where
			event_type = walletIdPrefixChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
    				event_payload #>> '{walletIdPrefix}' AS "prefix",
					occurred_on as "latestUpdate"
   				FROM "walletMgmtEventsRepository"
  				WHERE
				event_type = walletIdPrefixChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{walletIdPrefix}' AS "prefix",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletMgmtEventsRepository"
  		 		WHERE
		 		event_type = walletIdMetaInfoAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc;

			end if;
		else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{walletIdPrefix}' AS "prefix",
			occurred_on as "latestUpdate"
   		 	FROM "walletMgmtEventsRepository"
  		 	WHERE
		 	event_type = walletIdMetaInfoAddedEvent
		 	order by occurred_on desc;
		end if;
	end loop;

end;
$$;


--
-- Name: walletMgmt.walletMetaInfo..walletId.suffix(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletMgmt.walletMetaInfo..walletId.suffix"() RETURNS TABLE("programManagerId" text, "walletIdSuffix" text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	walletIdSuffixChangeEvent text;
	walletIdMetaInfoAddedEvent text;
	limitChangedExists bool;
begin
	walletIdSuffixChangeEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletIdSuffixChanged';
	walletIdMetaInfoAddedEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletMetaInfoInitialised';

	for aRow in (select * from "programManagers")
	loop
		programManagerId = aRow."name";

		limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'RegularWalletIdSuffixChanged')
			from "walletMgmtEventsRepository");

		if (limitChangedExists = true) then

			if (EXISTS(select * from "walletMgmtEventsRepository" where
			event_type = walletIdSuffixChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
    				event_payload #>> '{walletIdSuffix}' AS "suffix",
					occurred_on as "latestUpdate"
   				FROM "walletMgmtEventsRepository"
  				WHERE
				event_type = walletIdSuffixChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{walletIdSuffix}' AS "suffix",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletMgmtEventsRepository"
  		 		WHERE
		 		event_type = walletIdMetaInfoAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc;

			end if;
		else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{walletIdSuffix}' AS "suffix",
			occurred_on as "latestUpdate"
   		 	FROM "walletMgmtEventsRepository"
  		 	WHERE
		 	event_type = walletIdMetaInfoAddedEvent
		 	order by occurred_on desc;
		end if;
	end loop;

end;
$$;


--
-- Name: walletMgmt.walletMetaInfo..walletInteroperableId.prefix(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletMgmt.walletMetaInfo..walletInteroperableId.prefix"() RETURNS TABLE("programManagerId" text, perfix text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	prefixChangeEvent text;
	walletIdMetaInfoAddedEvent text;
	limitChangedExists bool;
begin
	prefixChangeEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletInterOperableIdPrefixChanged';
	walletIdMetaInfoAddedEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletMetaInfoInitialised';

	for aRow in (select * from "programManagers")
	loop
		programManagerId = aRow."name";

		limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'RegularWalletInterOperableIdPrefixChanged')
			from "walletMgmtEventsRepository");

		if (limitChangedExists = true) then

			if (EXISTS(select * from "walletMgmtEventsRepository" where
			event_type = prefixChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
    				event_payload #>> '{interOperableWalletIdPrefix}' AS "prefix",
					occurred_on as "latestUpdate"
   				FROM "walletMgmtEventsRepository"
  				WHERE
				event_type = prefixChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{interOperableWalletIdPrefix}' AS "prefix",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletMgmtEventsRepository"
  		 		WHERE
		 		event_type = walletIdMetaInfoAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc;

			end if;
		else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{interOperableWalletIdPrefix}' AS "prefix",
			occurred_on as "latestUpdate"
   		 	FROM "walletMgmtEventsRepository"
  		 	WHERE
		 	event_type = walletIdMetaInfoAddedEvent
		 	order by occurred_on desc;
		end if;
	end loop;

end;
$$;


--
-- Name: walletMgmt.walletMetaInfo..walletInteroperableId.suffix(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletMgmt.walletMetaInfo..walletInteroperableId.suffix"() RETURNS TABLE("programManagerId" text, suffix text, "lastUpdate" timestamp with time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManagerId text;
	suffixChangeEvent text;
	walletIdMetaInfoAddedEvent text;
	limitChangedExists bool;
begin
	suffixChangeEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletInterOperableIdSuffixChanged';
	walletIdMetaInfoAddedEvent = 'com.integra.walletmgmt.domain.model.WalletMetaInfo.RegularWalletMetaInfo.RegularWalletMetaInfoInitialised';

	for aRow in (select * from "programManagers")
	loop
		programManagerId = aRow."name";

		limitChangedExists = EXISTS(
			select event_type, REGEXP_MATCHES(event_type, 'RegularWalletInterOperableIdSuffixChanged')
			from "walletMgmtEventsRepository");

		if (limitChangedExists = true) then

			if (EXISTS(select * from "walletMgmtEventsRepository" where
			event_type = suffixChangeEvent
			AND event_payload #>> '{programManagerId,id}' = programManagerId) = true) then

				RETURN QUERY
				SELECT
				 	event_payload #>> '{programManagerId,id}',
    				event_payload #>> '{interOperableWalletIdSuffix}' AS "suffix",
					occurred_on as "latestUpdate"
   				FROM "walletMgmtEventsRepository"
  				WHERE
				event_type = suffixChangeEvent
				AND
				event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc LIMIT 1;

			else

				RETURN QUERY
		 		SELECT
				event_payload #>> '{programManagerId,id}',
				event_payload #>> '{interOperableWalletIdSuffix}' AS "suffix",
			 	occurred_on as "latestUpdate"
   		 		FROM "walletMgmtEventsRepository"
  		 		WHERE
		 		event_type = walletIdMetaInfoAddedEvent
		 		AND event_payload #>> '{programManagerId,id}' = programManagerId
				order by occurred_on desc;

			end if;
		else
			RETURN QUERY
		 	SELECT
			event_payload #>> '{programManagerId,id}',
			event_payload #>> '{interOperableWalletIdSuffix}' AS "suffix",
			occurred_on as "latestUpdate"
   		 	FROM "walletMgmtEventsRepository"
  		 	WHERE
		 	event_type = walletIdMetaInfoAddedEvent
		 	order by occurred_on desc;
		end if;
	end loop;

end;
$$;


--
-- Name: walletTransfer.regularWallet.netAvailableAmount(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.regularWallet.netAvailableAmount"() RETURNS TABLE("programManager" text, available_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
	lockedAmountEntryExists bool;
	lockedAmtCreditedEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		"programManager" := programManager;

		creditEntryExists = EXISTS(select 1 from "regularWalletCreditedAvailableAmt"
						  where "regularWalletCreditedAvailableAmt"."programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "regularWalletDebitedAvailableAmt"
						  where "regularWalletDebitedAvailableAmt"."programManager"=programManager);

		lockedAmountEntryExists = EXISTS(select 1 from "regularWalletLockedAmt"
						  where "regularWalletLockedAmt"."programManager"=programManager);

		lockedAmtCreditedEntryExists = EXISTS(select 1 from "regularWalletLockedAmountCredited"
						  where "regularWalletLockedAmountCredited"."programManager"=programManager);


		if ((creditEntryExists = false) and (debitEntryExists = false)
		   and (lockedAmountEntryExists = false) and (lockedAmtCreditedEntryExists = false)) then
			available_amount := 0.0;
		else
			available_amount :=
			(select coalesce(sum(amount), 0) from "regularWalletCreditedAvailableAmt"
		 	where "regularWalletCreditedAvailableAmt"."programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "regularWalletDebitedAvailableAmt"
		 	where "regularWalletDebitedAvailableAmt"."programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "regularWalletLockedAmt"
		 	where "regularWalletLockedAmt"."programManager"=programManager)
			+
			(select coalesce(sum(amount), 0) from "regularWalletLockedAmountCredited"
		 	where "regularWalletLockedAmountCredited"."programManager"=programManager);



		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.regularWallet.netLockedAmount(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.regularWallet.netLockedAmount"() RETURNS TABLE("programManager" text, "netLockedAmount" double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	lockedAmountEntryExists bool;
	unlockedAmountEntryExists bool;
	lockedAmtCreditedEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		"programManager" := programManager;

		lockedAmountEntryExists = EXISTS(select 1 from "regularWalletLockedAmt"
						  where "regularWalletLockedAmt"."programManager"=programManager);

		unlockedAmountEntryExists = EXISTS(select 1 from "regularWalletUnLockedAmt"
						  where "regularWalletUnLockedAmt"."programManager"=programManager);

		lockedAmtCreditedEntryExists = EXISTS(select 1 from "regularWalletLockedAmountCredited"
						  where "regularWalletLockedAmountCredited"."programManager"=programManager);

		if ((lockedAmountEntryExists = false) and (unlockedAmountEntryExists = false)
			and (lockedAmtCreditedEntryExists = false)) then
			"netLockedAmount" := 0.0;
		else
			"netLockedAmount" :=
			(select coalesce(sum(amount), 0) from "regularWalletLockedAmt"
		 	where "regularWalletLockedAmt"."programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "regularWalletUnLockedAmt"
		 	where "regularWalletUnLockedAmt"."programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "regularWalletLockedAmountCredited"
		 	where "regularWalletLockedAmountCredited"."programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.regularWallet.totalAmount(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.regularWallet.totalAmount"() RETURNS TABLE(program_manager text, "totalAmount" double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	netAvailAmountEntryExists bool;
	netLockedAmountEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		netAvailAmountEntryExists =
		EXISTS(select 1 from "walletTransfer.regularWallet.netAvailableAmount"());

		netLockedAmountEntryExists =
		EXISTS(select 1 from "walletTransfer.regularWallet.netLockedAmount"());


		if ((netAvailAmountEntryExists = false) and (netLockedAmountEntryExists = false)) then
			"totalAmount" := 0.0;
		else
			"totalAmount" :=
			(select coalesce(available_amount, 0) from "walletTransfer.regularWallet.netAvailableAmount"()
		 	where "programManager"=programManager)
			-
			(select coalesce("netLockedAmount", 0) from "walletTransfer.regularWallet.netLockedAmount"()
		 	where "programManager"=programManager);
		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.balanceLimits(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.balanceLimits"() RETURNS TABLE(program_manager text, system_account text, "lowerLimit" text, upperlimit text, "isEnabled" text, "lastUpdate" timestamp without time zone)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	sysAccount text;
	programManager text;
	changeEventsExists bool;
	sysAccountCreatedEvent text;
	balanceLimitChangedEvent text;
	balanceLimitEnabledEvent text;
	balanceLimitDisabledEvent text;

begin
	sysAccountCreatedEvent = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCreated';
	balanceLimitChangedEvent = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountBalanceLimitsChanged';
	balanceLimitEnabledEvent = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountBalanceLimitsEnabled';
	balanceLimitDisabledEvent = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountBalanceLimitsDisabled';

	for aRow in (select "systemAccount", "programManager" from "systemAccountUnderProgramMngr")
	loop
		sysAccount = aRow."systemAccount";
		programManager = aRow."programManager";

		program_manager := programManager;
		system_account := sysAccount;

		changeEventsExists =
		EXISTS(select 1 from "walletTransferEventsRepository"
						  where event_type in
			   (balanceLimitChangedEvent,
			   balanceLimitEnabledEvent,
			   balanceLimitDisabledEvent)
		);

		if ((changeEventsExists = false)) then
			return query
			select event_payload #>> '{programManagerId, id}',
			event_payload #>> '{systemAccountId, id}',
			event_payload #>> '{balanceLimits, lowerLimit}',
			event_payload #>> '{balanceLimits, upperLimit}',
			event_payload #>> '{balanceLimits, enable}'
			from "walletTransferEventsRepository" where
			event_type = sysAccountCreatedEvent AND
			event_payload #>> '{programManagerId, id}' = programManager and
			event_payload #>> '{systemAccountId, id}' = sysAccount;
		else
			return query
			select event_payload #>> '{programManagerId, id}',
			event_payload #>> '{systemAccountId, id}',
			event_payload #>> '{balanceLimits, lowerLimit}',
			event_payload #>> '{balanceLimits, upperLimit}',
			event_payload #>> '{balanceLimits, enable}',
			occurred_on as "lastUpdate"
			from "walletTransferEventsRepository" where
			event_type in
			(balanceLimitChangedEvent,
			 balanceLimitEnabledEvent,
			 balanceLimitDisabledEvent)
			AND
			event_payload #>> '{programManagerId, id}' = programManager and
			event_payload #>> '{systemAccountId, id}' = sysAccount
			order by occurred_on desc limit 1;
		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.netAvaiableAmt(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.netAvaiableAmt"() RETURNS TABLE(program_manager text, available_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
	lockedAmtEntryExists bool;
	lockedAmtCreditedEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		creditEntryExists =
		EXISTS(select 1 from "systemAccountCreditedAvailableAmtEach"
						  where "programManager"=programManager);

		debitEntryExists =
		EXISTS(select 1 from "systemAccountDebitedAvailableAmtEach"
						  where "programManager"=programManager);

		lockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtEach"
						  where "programManager"=programManager);

		lockedAmtCreditedEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtCreditedEach"
						  where "programManager"=programManager);

		if ((creditEntryExists = false) and (debitEntryExists = false) and
		   (lockedAmtEntryExists = false) and (lockedAmtCreditedEntryExists = false)) then
			available_amount := 0.0;
		else
			available_amount :=
			(select coalesce(sum(amount), 0) from "systemAccountCreditedAvailableAmtEach"
		 	where "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountDebitedAvailableAmtEach"
		 	where "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtEach"
		 	where "programManager"=programManager)
			+
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtCreditedEach"
		 	where "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.netAvaiableAmtEach(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.netAvaiableAmtEach"() RETURNS TABLE(program_manager text, system_account text, available_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	sysAccount text;
	programManager text;
	creditEntryExists bool;
	debitEntryExists bool;
	lockedAmtEntryExists bool;
	lockedAmtCreditedEntryExists bool;
	netAvailableAmt float;

begin

	for aRow in (select "systemAccount", "programManager" from "systemAccountUnderProgramMngr")
	loop
		sysAccount = aRow."systemAccount";
		programManager = aRow."programManager";

		program_manager := programManager;
		system_account := sysAccount;

		creditEntryExists = EXISTS(select 1 from "systemAccountCreditedAvailableAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		debitEntryExists = EXISTS(select 1 from "systemAccountDebitedAvailableAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		lockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtEach"
						 where "systemAccount"=sysAccount and "programManager"=programManager);

		lockedAmtCreditedEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtCreditedEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		if ((creditEntryExists = false) and (debitEntryExists = false) and
		   (lockedAmtEntryExists = false) and (lockedAmtCreditedEntryExists = false)) then
			available_amount := 0.0;
		else
			available_amount :=
			(select coalesce(sum(amount), 0) from "systemAccountCreditedAvailableAmtEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountDebitedAvailableAmtEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager)
			+
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtCreditedEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.netLockedAmt(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.netLockedAmt"() RETURNS TABLE(program_manager text, locked_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	lockedAmtEntryExists bool;
	unlockedAmtEntryExists bool;
	lockedAmtCreditedEntryExists bool;
begin

	for aRow in (select name from "programManagers")
	loop

		programManager = aRow.name;
		program_manager := programManager;

		lockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtEach"
						  where "programManager"=programManager);

		unlockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountUnlockedAmtEach"
						  where "programManager"=programManager);

		lockedAmtCreditedEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtCreditedEach"
						  where "programManager"=programManager);

		if ((lockedAmtEntryExists = false) and
		   (unlockedAmtEntryExists = false) and (lockedAmtCreditedEntryExists = false)) then
			locked_amount := 0.0;
		else
			locked_amount :=
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtEach"
		 	where "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountUnlockedAmtEach"
		 	where "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtCreditedEach"
		 	where "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.netLockedAmtEach(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.netLockedAmtEach"() RETURNS TABLE(program_manager text, system_account text, locked_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	sysAccount text;
	programManager text;
	lockedAmtEntryExists bool;
	unlockedAmtEntryExists bool;
	lockedAmtCreditedEntryExists bool;
	netAvailableAmt float;

begin

	for aRow in (select "systemAccount", "programManager" from "systemAccountUnderProgramMngr")
	loop
		sysAccount = aRow."systemAccount";
		programManager = aRow."programManager";

		program_manager := programManager;
		system_account := sysAccount;

		lockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		unlockedAmtEntryExists =
		EXISTS(select 1 from "systemAccountUnlockedAmtEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		lockedAmtCreditedEntryExists =
		EXISTS(select 1 from "systemAccountLockedAmtCreditedEach"
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		if ((lockedAmtEntryExists = false) and
		   (unlockedAmtEntryExists = false) and (lockedAmtCreditedEntryExists = false)) then
			locked_amount := 0.0;
		else
			locked_amount :=
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountUnlockedAmtEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager)
			-
			(select coalesce(sum(amount), 0) from "systemAccountLockedAmtCreditedEach"
		 	where "systemAccount"=sysAccount and "programManager"=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.totalAmt(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.totalAmt"() RETURNS TABLE("programManager" text, total_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	programManager text;
	netAvailableAmtExists bool;
	netLockedAmtExists bool;
begin

	for aRow in (select name from "programManagers")
	loop
		programManager = aRow."name";

		"programManager" := programManager;

		netAvailableAmtExists =
		EXISTS(select 1 from "walletTransfer.systemAccount.netAvaiableAmtEach"()
						  where program_manager=programManager);

		netLockedAmtExists =
		EXISTS(select 1 from "walletTransfer.systemAccount.netLockedAmtEach"()
						  where "programManager"=programManager);

		if ((netAvailableAmtExists = false) and
		   (netLockedAmtExists = false)) then
			total_amount := 0.0;
		else
			total_amount :=
			(select coalesce(sum(available_amount), 0) from "walletTransfer.systemAccount.netAvaiableAmtEach"()
		 	 where program_manager=programManager)
			-
			(select coalesce(sum(locked_amount), 0) from "walletTransfer.systemAccount.netLockedAmtEach"()
		 	 where program_manager=programManager);

		end if;
		return next;

	end loop;


end;
$$;


--
-- Name: walletTransfer.systemAccount.totalAmtEach(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public."walletTransfer.systemAccount.totalAmtEach"() RETURNS TABLE("programManager" text, "systemAccount" text, total_amount double precision)
    LANGUAGE plpgsql
    AS $$
declare
	aRow RECORD;
	sysAccount text;
	programManager text;
	netAvailableAmtEachExists bool;
	netLockedAmtEachExists bool;

begin

	for aRow in (select "systemAccountUnderProgramMngr"."systemAccount",
				 "systemAccountUnderProgramMngr"."programManager" from "systemAccountUnderProgramMngr")
	loop
		sysAccount = aRow."systemAccount";
		programManager = aRow."programManager";

		"programManager" := programManager;
		"systemAccount" := sysAccount;

		netAvailableAmtEachExists =
		EXISTS(select 1 from "walletTransfer.systemAccount.netAvaiableAmtEach"()
						  where system_account=sysAccount and program_manager=programManager);

		netLockedAmtEachExists =
		EXISTS(select 1 from "walletTransfer.systemAccount.netLockedAmtEach"()
						  where "systemAccount"=sysAccount and "programManager"=programManager);

		if ((netAvailableAmtEachExists = false) and
		   (netLockedAmtEachExists = false)) then
			total_amount := 0.0;
		else
			total_amount :=
			(select coalesce(sum(available_amount), 0) from "walletTransfer.systemAccount.netAvaiableAmtEach"()
		 	 where system_account=sysAccount and program_manager=programManager)
			-
			(select coalesce(sum(locked_amount), 0) from "walletTransfer.systemAccount.netLockedAmtEach"()
		 	 where system_account=sysAccount and program_manager=programManager);

		end if;
		return next;

	end loop;


end;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: walletComplianceEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletComplianceEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: MinimalKycGroupLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."MinimalKycGroupLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.GroupLimits.MinimalKycGroupLimitsIntialised'::text);


--
-- Name: MinimalKycIssuerLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."MinimalKycIssuerLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.IssuerLimits.MinimalKycIssuerLimitsInitialised'::text);


--
-- Name: MinimalKycProgramMngrLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."MinimalKycProgramMngrLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.ProgramMngrLimits.MinimalKycProgramMngrLimitsInitialised'::text);


--
-- Name: MinimalKycRegAuthLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."MinimalKycRegAuthLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.RegulatoryAuthorityLimits.MinimalKycRegAuthLimitsInitialised'::text);


--
-- Name: MinimalKycWalletTagLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."MinimalKycWalletTagLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{tagId,id}'::text[]) AS "tagId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.MinimalKycLimits.WalletTagLimits.MinimalKycWalletTagLimitsInitialised'::text);


--
-- Name: applicationExceptionRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."applicationExceptionRepository" (
    defined_error_code character varying NOT NULL,
    error_code character varying NOT NULL,
    application_exception character varying NOT NULL
);


--
-- Name: applicationExceptionsEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."applicationExceptionsEventsRepository" (
    event_id character varying NOT NULL,
    correlation_id character varying NOT NULL,
    transaction_id character varying NOT NULL,
    client_ip_address character varying NOT NULL,
    latitude character varying NOT NULL,
    longitude character varying NOT NULL,
    event_type character varying NOT NULL,
    occurred_on timestamp with time zone NOT NULL,
    event_payload jsonb,
    client_id character varying,
    client_request_id character varying
);


--
-- Name: walletTransferEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletTransferEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp without time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: customFieldsByProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customFieldsByProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{name}'::text[]) AS "customField",
    ("walletTransferEventsRepository".event_payload #>> '{description}'::text[]) AS description,
    "walletTransferEventsRepository".occurred_on AS createdon
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.CustomFields.CustomFieldCreated'::text)
  ORDER BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]);


--
-- Name: customFieldsTotal; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customFieldsTotal" AS
 SELECT count(*) AS "customFields"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.CustomFields.CustomFieldCreated'::text);


--
-- Name: customFieldsTotalByProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customFieldsTotalByProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "customFields"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.CustomFields.CustomFieldCreated'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: customerMgmtEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."customerMgmtEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: customerAddedCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerAddedCount" AS
 SELECT count(*) AS count
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.Person.PersonAdded'::text);


--
-- Name: customerAddedUnderProgrammngrCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerAddedUnderProgrammngrCount" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "customerAdded"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.Person.PersonAdded'::text)
  GROUP BY ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: customerMgmtCustomFields; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerMgmtCustomFields" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("customerMgmtEventsRepository".event_payload #>> '{name}'::text[]) AS name,
    ("customerMgmtEventsRepository".event_payload #>> '{description}'::text[]) AS description
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldCreated'::text);


--
-- Name: customerMgmtDomainConfig; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerMgmtDomainConfig" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{kycConfiguration}'::text[]) AS "kycConfiguration"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationAdded'::text);


--
-- Name: customerMgmtGroup; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerMgmtGroup" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("customerMgmtEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("customerMgmtEventsRepository".event_payload #>> '{name}'::text[]) AS name,
    ("customerMgmtEventsRepository".event_payload #>> '{description}'::text[]) AS description
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.Group.GroupAdded'::text);


--
-- Name: customerMgmtGroupDomainConfig; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerMgmtGroupDomainConfig" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("customerMgmtEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("customerMgmtEventsRepository".event_payload #>> '{kycConfiguration}'::text[]) AS "kycConfiguration",
    "customerMgmtEventsRepository".occurred_on AS "lastChange"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigAdded'::text)
  ORDER BY "customerMgmtEventsRepository".occurred_on DESC;


--
-- Name: customerMgmtProgramMngrDomainConfig; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerMgmtProgramMngrDomainConfig" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("customerMgmtEventsRepository".event_payload #>> '{kycConfiguration}'::text[]) AS "kycConfiguration"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigAdded'::text);


--
-- Name: customerRegisteredCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerRegisteredCount" AS
 SELECT count(*) AS count
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.Person.PersonRegistered'::text);


--
-- Name: customerRegisteredUnderProgrammngrCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerRegisteredUnderProgrammngrCount" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "customerRegistered"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.Person.PersonRegistered'::text)
  GROUP BY ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: customerYetToPerformKyc; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."customerYetToPerformKyc" AS
 SELECT (( SELECT "customerRegisteredCount".count
           FROM public."customerRegisteredCount") - ( SELECT "customerAddedCount".count
           FROM public."customerAddedCount")) AS count;


--
-- Name: fullKycGroupLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."fullKycGroupLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.GroupLimits.FullKycGroupLimitsIntialised'::text);


--
-- Name: fullKycIssuerLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."fullKycIssuerLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.IssuerLimits.FullKycIssuerLimitsInitialised'::text);


--
-- Name: fullKycProgramMngrLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."fullKycProgramMngrLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.ProgramMngrLimits.FullKycProgramMngrLimitsInitialised'::text);


--
-- Name: fullKycRegAuthLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."fullKycRegAuthLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.RegulatoryAuthorityLimits.FullKycRegAuthLimitsInitialised'::text);


--
-- Name: fullKycWalletTagLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."fullKycWalletTagLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{tagId,id}'::text[]) AS "tagId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.FullKycLimits.WalletTagLimits.FullKycWalletTagLimitsInitialised'::text);


--
-- Name: iamEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."iamEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: iwallet.eventlogging.db_connection; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.db_connection" AS
 SELECT pg_stat_database.datname,
    pg_stat_database.numbackends
   FROM pg_stat_database
  WHERE (pg_stat_database.datname = 'eventLogging'::name);


--
-- Name: iwallet.eventlogging.db_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.db_size" AS
 SELECT t1.datname AS db_name,
    pg_size_pretty(pg_database_size(t1.datname)) AS db_size
   FROM pg_database t1
  WHERE (t1.datname = 'eventLogging'::name);


--
-- Name: iwallet.eventlogging.index_info; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.index_info" AS
 SELECT pg_indexes.tablename,
    pg_indexes.indexname,
    pg_indexes.indexdef
   FROM (pg_indexes
     JOIN pg_statio_user_tables ON ((pg_statio_user_tables.relname = pg_indexes.tablename)));


--
-- Name: iwallet.eventlogging.slow_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.slow_query" AS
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
  WHERE ((pg_user.usename = 'eventlogging'::name) AND (pg_database.datname = 'eventLogging'::name) AND (pg_stat_statements.query ~ similar_to_escape('%(SELECT|INSERT)%'::text)));


--
-- Name: iwallet.eventlogging.insert_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.insert_query" AS
 SELECT "iwallet.eventlogging.slow_query".usename,
    "iwallet.eventlogging.slow_query".userid,
    "iwallet.eventlogging.slow_query".datname,
    "iwallet.eventlogging.slow_query".dbid,
    "iwallet.eventlogging.slow_query".query,
    "iwallet.eventlogging.slow_query".calls,
    "iwallet.eventlogging.slow_query".total_exec_time,
    "iwallet.eventlogging.slow_query".min_exec_time,
    "iwallet.eventlogging.slow_query".max_exec_time,
    "iwallet.eventlogging.slow_query".mean_exec_time
   FROM public."iwallet.eventlogging.slow_query"
  WHERE ("iwallet.eventlogging.slow_query".query ~ similar_to_escape('%INSERT%'::text));


--
-- Name: iwallet.eventlogging.select_query; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.select_query" AS
 SELECT "iwallet.eventlogging.slow_query".usename,
    "iwallet.eventlogging.slow_query".userid,
    "iwallet.eventlogging.slow_query".datname,
    "iwallet.eventlogging.slow_query".dbid,
    "iwallet.eventlogging.slow_query".query,
    "iwallet.eventlogging.slow_query".calls,
    "iwallet.eventlogging.slow_query".total_exec_time,
    "iwallet.eventlogging.slow_query".min_exec_time,
    "iwallet.eventlogging.slow_query".max_exec_time,
    "iwallet.eventlogging.slow_query".mean_exec_time
   FROM public."iwallet.eventlogging.slow_query"
  WHERE ("iwallet.eventlogging.slow_query".query ~ similar_to_escape('%SELECT%'::text));


--
-- Name: iwallet.eventlogging.table_size; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."iwallet.eventlogging.table_size" AS
 SELECT pg_statio_user_tables.relname AS table_name,
    pg_size_pretty(pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Total Size",
    pg_size_pretty(pg_indexes_size((pg_statio_user_tables.relid)::regclass)) AS "Index Size",
    pg_size_pretty(pg_relation_size((pg_statio_user_tables.relid)::regclass)) AS "Actual Size"
   FROM pg_statio_user_tables
  ORDER BY (pg_total_relation_size((pg_statio_user_tables.relid)::regclass)) DESC;


--
-- Name: kycProcessedSuccessfullyCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."kycProcessedSuccessfullyCount" AS
 SELECT count(*) AS count
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.StatusChangedToSuccess'::text);


--
-- Name: kycProcessedSuccessfullyCountForEachProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."kycProcessedSuccessfullyCountForEachProgramMngr" AS
 SELECT ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "kycSuccess"
   FROM public."customerMgmtEventsRepository"
  WHERE (("customerMgmtEventsRepository".event_type)::text = 'com.integra.customermgmt.domain.model.KYC.StatusChangedToSuccess'::text)
  GROUP BY ("customerMgmtEventsRepository".event_payload #>> '{programManagerId,id}'::text[]);


--
-- Name: noKycGroupLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."noKycGroupLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.GroupLimits.NoKycGroupLimitsIntialised'::text);


--
-- Name: noKycIssuerLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."noKycIssuerLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.IssuerLimits.NoKycIssuerLimitsInitialised'::text);


--
-- Name: noKycProgramMngrLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."noKycProgramMngrLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.ProgramMngrLimits.NoKycProgramMngrLimitsInitialised'::text);


--
-- Name: noKycRegAuthLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."noKycRegAuthLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.RegulatoryAuthorityLimits.NoKycRegAuthLimitsInitialised'::text);


--
-- Name: noKycWalletTagLimits; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."noKycWalletTagLimits" AS
 SELECT ("walletComplianceEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletComplianceEventsRepository".event_payload #>> '{groupId,id}'::text[]) AS "groupId",
    ("walletComplianceEventsRepository".event_payload #>> '{tagId,id}'::text[]) AS "tagId",
    ("walletComplianceEventsRepository".event_payload #>> '{balanceLimit}'::text[]) AS "balanceLimit"
   FROM public."walletComplianceEventsRepository"
  WHERE (("walletComplianceEventsRepository".event_type)::text = 'com.integra.walletcompliance.domain.model.WalletLimit.NoKycLimits.WalletTagLimits.NoKycWalletTagLimitsInitialised'::text);


--
-- Name: programMngrMgmtEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."programMngrMgmtEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp without time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: programManagers; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."programManagers" AS
 SELECT ("programMngrMgmtEventsRepository".event_payload ->> 'name'::text) AS name,
    ("programMngrMgmtEventsRepository".event_payload ->> 'status'::text) AS status,
    "programMngrMgmtEventsRepository".occurred_on AS "createdOn"
   FROM public."programMngrMgmtEventsRepository"
  WHERE (("programMngrMgmtEventsRepository".event_type)::text = 'com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerAdded'::text)
  ORDER BY "programMngrMgmtEventsRepository".occurred_on DESC;


--
-- Name: programManagersCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."programManagersCount" AS
 SELECT count(*) AS count
   FROM public."programMngrMgmtEventsRepository"
  WHERE (("programMngrMgmtEventsRepository".event_type)::text = 'com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerAdded'::text);


--
-- Name: regularWalletCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletCount" AS
 SELECT count(*) AS wallets
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletOpened'::text);


--
-- Name: regularWalletCountByProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletCountByProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS wallets
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletOpened'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: regularWalletCreditCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletCreditCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS credits
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: regularWalletCreditedAvailableAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletCreditedAvailableAmt" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision)) DESC;


--
-- Name: regularWalletDebitCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletDebitCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS debits
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletDebited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: regularWalletDebitedAvailableAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletDebitedAvailableAmt" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletDebited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision)) DESC;


--
-- Name: regularWalletLockedAmountCredited; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletLockedAmountCredited" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletLockedAmountCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision)) DESC;


--
-- Name: regularWalletLockedAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletLockedAmt" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletBalanceLocked'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision)) DESC;


--
-- Name: regularWalletPaymentProcessed; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletPaymentProcessed" AS
 SELECT count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.WalletPaymentProcessed'::text);


--
-- Name: regularWalletPaymentProcessedAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletPaymentProcessedAmt" AS
 SELECT sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision) AS sum
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.WalletPaymentProcessed'::text);


--
-- Name: regularWalletPaymentProcessedForEachTransferType; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletPaymentProcessedForEachTransferType" AS
 SELECT count(*) AS total,
    ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]) AS "transferId"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.WalletPaymentProcessed'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]);


--
-- Name: regularWalletPaymentProcessedUnderProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletPaymentProcessedUnderProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "regularWalletPayment"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.WalletPaymentProcessed'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: regularWalletUnLockedAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletUnLockedAmt" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletBalanceUnlocked'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision)) DESC;


--
-- Name: regularWalletUnderProgrammngrCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."regularWalletUnderProgrammngrCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "regularWallet"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.FiatWallet.RegularWalletOpened'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: sysAccPaymentProcessedForEachTransferType; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."sysAccPaymentProcessedForEachTransferType" AS
 SELECT count(*) AS total,
    ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]) AS "transferId"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.SystemPaymentProcessed'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]);


--
-- Name: systemAccountCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountCount" AS
 SELECT count(*) AS "noOfSystemAccount"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCreated'::text);


--
-- Name: systemAccountCreditCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountCreditCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: systemAccountCreditCountEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountCreditCountEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: systemAccountCreditedAvailableAmtEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountCreditedAvailableAmtEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]);


--
-- Name: systemAccountDebitCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountDebitCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountDebited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: systemAccountDebitCountEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountDebitCountEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountDebited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: systemAccountDebitedAvailableAmtEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountDebitedAvailableAmtEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    sum((("walletTransferEventsRepository".event_payload -> 'crDbAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountDebited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]);


--
-- Name: systemAccountLockedAmtCreditedEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountLockedAmtCreditedEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountLockedAmountCredited'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]);


--
-- Name: systemAccountLockedAmtEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountLockedAmtEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountBalanceLocked'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]);


--
-- Name: systemAccountPaymentProcessedAmt; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountPaymentProcessedAmt" AS
 SELECT sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision) AS sum
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.SystemPaymentProcessed'::text);


--
-- Name: systemAccountPaymentProcessedCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountPaymentProcessedCount" AS
 SELECT count(*) AS count
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.SystemPaymentProcessed'::text);


--
-- Name: systemAccountUnderProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountUnderProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    "walletTransferEventsRepository".occurred_on AS "createdOn"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCreated'::text)
  ORDER BY "walletTransferEventsRepository".occurred_on DESC;


--
-- Name: systemAccountUnderProgramMngrCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountUnderProgramMngrCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "systemAccount"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCreated'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]);


--
-- Name: systemAccountUnlockedAmtEach; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccountUnlockedAmtEach" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    sum((("walletTransferEventsRepository".event_payload -> 'lckUnlockAmount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountBalanceUnlocked'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]);


--
-- Name: systemAccounts; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemAccounts" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccount",
    "walletTransferEventsRepository".occurred_on AS "createdOn"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.SystemAccount.SystemAccountCreated'::text);


--
-- Name: systemPaymentProcessedUnderProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."systemPaymentProcessedUnderProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS "systemAccountPaymentProcessed"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: totalTransferProcessed; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."totalTransferProcessed" AS
 SELECT count(*) AS total
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]));


--
-- Name: transferAmtProcessedForEachType; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferAmtProcessedForEachType" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]) AS "definedTransfer",
    sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision) AS "processedAmt"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]))
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision));


--
-- Name: transferTypeList; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferTypeList" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS programmanagerid,
    ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]) AS id,
    ("walletTransferEventsRepository".event_payload ->> 'name'::text) AS name,
    ("walletTransferEventsRepository".event_payload ->> 'description'::text) AS description,
    "walletTransferEventsRepository".occurred_on AS "createdOn",
    ("walletTransferEventsRepository".event_payload #>> '{debitFromType}'::text[]) AS "debitFromType",
    ("walletTransferEventsRepository".event_payload #>> '{creditToType}'::text[]) AS "creditToType",
    ("walletTransferEventsRepository".event_payload #>> '{systemAccountId,id}'::text[]) AS "systemAccountId",
    ("walletTransferEventsRepository".event_payload #>> '{authorization}'::text[]) AS "authorization"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.TransferType.TransferTypeCreated'::text)
  ORDER BY "walletTransferEventsRepository".occurred_on DESC;


--
-- Name: transferAmtProcessedForEachDefinedTransfer; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferAmtProcessedForEachDefinedTransfer" AS
 SELECT tp."programManager",
    tp."definedTransfer",
    tl.name,
    tp."processedAmt"
   FROM (public."transferAmtProcessedForEachType" tp
     JOIN public."transferTypeList" tl ON ((tp."definedTransfer" = tl.id)))
  ORDER BY tp."processedAmt" DESC;


--
-- Name: transferProcessedAmtByProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferProcessedAmtByProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision) AS "processedAmt"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]))
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision));


--
-- Name: transferProcessedAmtTotal; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferProcessedAmtTotal" AS
 SELECT sum((("walletTransferEventsRepository".event_payload -> 'amount'::text))::double precision) AS amount
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]));


--
-- Name: transferProcessedForEachType; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferProcessedForEachType" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManagerId",
    ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[]) AS "transferTypeId",
    count(*) AS transfers
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]))
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]), ("walletTransferEventsRepository".event_payload #>> '{transferTypeId,id}'::text[])
  ORDER BY (count(*));


--
-- Name: transferProcessedForEachDefinedTransfer; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferProcessedForEachDefinedTransfer" AS
 SELECT tp."programManagerId",
    tp."transferTypeId",
    tl.name,
    tp.transfers
   FROM (public."transferProcessedForEachType" tp
     JOIN public."transferTypeList" tl ON ((tp."transferTypeId" = tl.id)))
  ORDER BY tp.transfers DESC;


--
-- Name: transferProcessedUnderEachProgramMngr; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferProcessedUnderEachProgramMngr" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS "programManager",
    count(*) AS total
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = ANY (ARRAY[('com.integra.walletTransfer.domain.model.Transfer.SystemPayment.SystemPaymentProcessed'::character varying)::text, ('com.integra.walletTransfer.domain.model.Transfer.WalletPayment.WalletPaymentProcessed'::character varying)::text]))
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: transferTypeCount; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."transferTypeCount" AS
 SELECT ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[]) AS programmanagerid,
    count(*) AS "transferTypes"
   FROM public."walletTransferEventsRepository"
  WHERE (("walletTransferEventsRepository".event_type)::text = 'com.integra.walletTransfer.domain.model.Transfer.TransferType.TransferTypeCreated'::text)
  GROUP BY ("walletTransferEventsRepository".event_payload #>> '{programManagerId,id}'::text[])
  ORDER BY (count(*)) DESC;


--
-- Name: walletCommissionEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletCommissionEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: walletBankingEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletBankingEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: walletMetaInfo; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."walletMetaInfo" AS
 SELECT 1 AS "?column?";


--
-- Name: walletMgmtEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletMgmtEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp with time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: walletMgmtDomainConfig; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."walletMgmtDomainConfig" AS
 SELECT ("walletMgmtEventsRepository".event_payload #>> '{walletConfiguration}'::text[]) AS "walletConfiguration"
   FROM public."walletMgmtEventsRepository"
  WHERE (("walletMgmtEventsRepository".event_type)::text = 'com.integra.walletmgmt.domain.model.DomainConfiguration.DomainConfigurationAdded'::text);


--
-- Name: walletMgmtProgramMngrDomainConfig; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."walletMgmtProgramMngrDomainConfig" AS
 SELECT ("walletMgmtEventsRepository".event_payload #>> '{programMngrId,id}'::text[]) AS "programManagerId",
    ("walletMgmtEventsRepository".event_payload #>> '{walletConfiguration}'::text[]) AS "walletConfiguration"
   FROM public."walletMgmtEventsRepository"
  WHERE (("walletMgmtEventsRepository".event_type)::text = 'com.integra.walletmgmt.domain.model.DomainConfiguration.ProgramManagerConfiguration.ProgramMngrDomainConfigAdded'::text);


--
-- Name: walletTags; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public."walletTags" AS
 SELECT ("walletMgmtEventsRepository".event_payload #>> '{programMngrId,id}'::text[]) AS "programManagerId",
    ("walletMgmtEventsRepository".event_payload #>> '{groupID,id}'::text[]) AS "groupId",
    ("walletMgmtEventsRepository".event_payload #>> '{tagId,id}'::text[]) AS "tagId",
    ("walletMgmtEventsRepository".event_payload #>> '{name}'::text[]) AS "tagName",
    ("walletMgmtEventsRepository".event_payload #>> '{description}'::text[]) AS "tagDescription"
   FROM public."walletMgmtEventsRepository"
  WHERE (("walletMgmtEventsRepository".event_type)::text = 'com.integra.walletmgmt.domain.model.Tag.TagCreated'::text);


--
-- Name: walletTransfer.paymentsEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletTransfer.paymentsEventsRepository" (
    event_id character varying NOT NULL,
    correlation_id character varying NOT NULL,
    transaction_id character varying NOT NULL,
    occurred_on timestamp without time zone NOT NULL,
    event_type character varying NOT NULL,
    "programManagerId.id" character varying NOT NULL,
    "transferTypeId.id" character varying,
    "transferId.id" character varying NOT NULL,
    "creditTo" character varying,
    "debitFrom" character varying,
    "creditToTagId" character varying,
    "debitFromTagId" character varying,
    "creditToGroupId" character varying,
    "debitFromGroupId" character varying,
    "creditToType" character varying,
    "debitFromType" character varying,
    amount numeric NOT NULL,
    event_payload character varying NOT NULL,
    client_id character varying,
    "transferStatus.status" character varying,
    "transferStatus.reason" character varying,
    latitude character varying,
    longitude character varying,
    client_ip_address character varying,
    client_request_id character varying
);


--
-- Name: walletTransferCbdc.paymentsEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletTransferCbdc.paymentsEventsRepository" (
    event_id character varying NOT NULL,
    correlation_id character varying NOT NULL,
    transaction_id character varying NOT NULL,
    occurred_on timestamp without time zone NOT NULL,
    event_type character varying NOT NULL,
    "programManagerId.id" character varying NOT NULL,
    "transferTypeId.id" character varying,
    "transferId.id" character varying NOT NULL,
    "fromType" character varying,
    "toType" character varying,
    "to" character varying,
    "toName" character varying,
    "toTagId" character varying,
    "toGroupId" character varying,
    "from" character varying,
    "fromName" character varying,
    "fromTagId" character varying,
    "fromGroupId" character varying,
    tokens jsonb NOT NULL,
    amount numeric DEFAULT 0 NOT NULL,
    "transferStatus" character varying NOT NULL,
    "failureReason" character varying,
    event_payload character varying NOT NULL,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: walletTransferCbdcEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletTransferCbdcEventsRepository" (
    event_id character varying,
    correlation_id character varying,
    transaction_id character varying,
    event_type character varying,
    occurred_on timestamp without time zone,
    event_payload jsonb,
    client_id character varying,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    client_request_id character varying
);


--
-- Name: walletUpdatedTransfer.paymentsEventsRepository; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."walletUpdatedTransfer.paymentsEventsRepository" (
    event_id character varying NOT NULL,
    correlation_id character varying NOT NULL,
    transaction_id character varying NOT NULL,
    client_id character varying,
    occurred_on timestamp without time zone NOT NULL,
    event_type character varying NOT NULL,
    "programManagerId.id" character varying NOT NULL,
    "transferTypeId.id" character varying,
    "transferId.id" character varying NOT NULL,
    "creditTo" character varying,
    "debitFrom" character varying,
    "creditToTagId" character varying,
    "debitFromTagId" character varying,
    "creditToGroupId" character varying,
    "debitFromGroupId" character varying,
    "creditToType" character varying,
    "debitFromType" character varying,
    amount numeric NOT NULL,
    event_payload character varying NOT NULL,
    client_ip_address character varying,
    latitude character varying,
    longitude character varying,
    "transferStatus.status" character varying,
    "transferStatus.reason" character varying,
    client_request_id character varying
);


--
-- Name: applicationExceptionRepository applicationExceptionRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionRepository"
    ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);


--
-- Name: applicationExceptionsEventsRepository applicationExceptionsEventsRepository_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."applicationExceptionsEventsRepository"
    ADD CONSTRAINT "applicationExceptionsEventsRepository_pkey" PRIMARY KEY (event_id);


--
-- Name: walletUpdatedTransfer.paymentsEventsRepository pk_transfer_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."walletUpdatedTransfer.paymentsEventsRepository"
    ADD CONSTRAINT pk_transfer_id PRIMARY KEY ("transferId.id");


--
-- Name: idx_amount; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_amount ON public."walletTransfer.paymentsEventsRepository" USING btree (amount) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_app_exceptions_client_request_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_app_exceptions_client_request_id ON public."applicationExceptionsEventsRepository" USING btree (client_request_id);


--
-- Name: idx_client_ip_address; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_client_ip_address ON public."walletTransfer.paymentsEventsRepository" USING btree (client_ip_address);


--
-- Name: idx_creditto; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_creditto ON public."walletTransfer.paymentsEventsRepository" USING btree ("creditTo") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_credittogroupid; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_credittogroupid ON public."walletTransfer.paymentsEventsRepository" USING btree ("creditToGroupId") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_credittotagid; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_credittotagid ON public."walletTransfer.paymentsEventsRepository" USING btree ("creditToTagId") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_credittotype; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_credittotype ON public."walletTransfer.paymentsEventsRepository" USING btree ("creditToType") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_debitfrom; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_debitfrom ON public."walletTransfer.paymentsEventsRepository" USING btree ("debitFrom") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_debitfromgroupid; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_debitfromgroupid ON public."walletTransfer.paymentsEventsRepository" USING btree ("debitFromGroupId") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_debitfromtagid; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_debitfromtagid ON public."walletTransfer.paymentsEventsRepository" USING btree ("debitFromTagId") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_debitfromtype; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_debitfromtype ON public."walletTransfer.paymentsEventsRepository" USING btree ("debitFromType") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_latitude; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_latitude ON public."walletTransfer.paymentsEventsRepository" USING btree (latitude);


--
-- Name: idx_longitude; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_longitude ON public."walletTransfer.paymentsEventsRepository" USING btree (longitude);


--
-- Name: idx_occurred_on; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_occurred_on ON public."walletTransfer.paymentsEventsRepository" USING btree (occurred_on) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_programmanagerid_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_programmanagerid_id ON public."walletTransfer.paymentsEventsRepository" USING btree ("programManagerId.id") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_transaction_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transaction_id ON public."walletTransfer.paymentsEventsRepository" USING btree (transaction_id) WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_transferid_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transferid_id ON public."walletTransfer.paymentsEventsRepository" USING btree ("transferId.id") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_transferstatus_reason; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transferstatus_reason ON public."walletTransfer.paymentsEventsRepository" USING btree ("transferStatus.reason");


--
-- Name: idx_transferstatus_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transferstatus_status ON public."walletTransfer.paymentsEventsRepository" USING btree ("transferStatus.status");


--
-- Name: idx_transfertypeid_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transfertypeid_id ON public."walletTransfer.paymentsEventsRepository" USING btree ("transferTypeId.id") WITH (fillfactor='100', deduplicate_items='true');


--
-- Name: idx_updated_transferstatus_reason; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_updated_transferstatus_reason ON public."walletUpdatedTransfer.paymentsEventsRepository" USING btree ("transferStatus.reason");


--
-- Name: idx_updated_transferstatus_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_updated_transferstatus_status ON public."walletUpdatedTransfer.paymentsEventsRepository" USING btree ("transferStatus.status");


--
-- Name: idx_wallet_updated_transfer_client_request_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wallet_updated_transfer_client_request_id ON public."walletUpdatedTransfer.paymentsEventsRepository" USING btree (client_request_id);


--
-- Name: TABLE "walletComplianceEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletComplianceEventsRepository" TO eventlogging;


--
-- Name: TABLE "MinimalKycGroupLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."MinimalKycGroupLimits" TO eventlogging;


--
-- Name: TABLE "MinimalKycIssuerLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."MinimalKycIssuerLimits" TO eventlogging;


--
-- Name: TABLE "MinimalKycProgramMngrLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."MinimalKycProgramMngrLimits" TO eventlogging;


--
-- Name: TABLE "MinimalKycRegAuthLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."MinimalKycRegAuthLimits" TO eventlogging;


--
-- Name: TABLE "MinimalKycWalletTagLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."MinimalKycWalletTagLimits" TO eventlogging;


--
-- Name: TABLE "applicationExceptionRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."applicationExceptionRepository" TO eventlogging;


--
-- Name: TABLE "applicationExceptionsEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."applicationExceptionsEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletTransferEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletTransferEventsRepository" TO eventlogging;


--
-- Name: TABLE "customFieldsByProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customFieldsByProgramMngr" TO eventlogging;


--
-- Name: TABLE "customFieldsTotal"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customFieldsTotal" TO eventlogging;


--
-- Name: TABLE "customFieldsTotalByProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customFieldsTotalByProgramMngr" TO eventlogging;


--
-- Name: TABLE "customerMgmtEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtEventsRepository" TO eventlogging;


--
-- Name: TABLE "customerAddedCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerAddedCount" TO eventlogging;


--
-- Name: TABLE "customerAddedUnderProgrammngrCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerAddedUnderProgrammngrCount" TO eventlogging;


--
-- Name: TABLE "customerMgmtCustomFields"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtCustomFields" TO eventlogging;


--
-- Name: TABLE "customerMgmtDomainConfig"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtDomainConfig" TO eventlogging;


--
-- Name: TABLE "customerMgmtGroup"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtGroup" TO eventlogging;


--
-- Name: TABLE "customerMgmtGroupDomainConfig"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtGroupDomainConfig" TO eventlogging;


--
-- Name: TABLE "customerMgmtProgramMngrDomainConfig"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerMgmtProgramMngrDomainConfig" TO eventlogging;


--
-- Name: TABLE "customerRegisteredCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerRegisteredCount" TO eventlogging;


--
-- Name: TABLE "customerRegisteredUnderProgrammngrCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerRegisteredUnderProgrammngrCount" TO eventlogging;


--
-- Name: TABLE "customerYetToPerformKyc"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."customerYetToPerformKyc" TO eventlogging;


--
-- Name: TABLE "fullKycGroupLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."fullKycGroupLimits" TO eventlogging;


--
-- Name: TABLE "fullKycIssuerLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."fullKycIssuerLimits" TO eventlogging;


--
-- Name: TABLE "fullKycProgramMngrLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."fullKycProgramMngrLimits" TO eventlogging;


--
-- Name: TABLE "fullKycRegAuthLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."fullKycRegAuthLimits" TO eventlogging;


--
-- Name: TABLE "fullKycWalletTagLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."fullKycWalletTagLimits" TO eventlogging;


--
-- Name: TABLE "iamEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iamEventsRepository" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.db_connection"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.db_connection" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.db_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.db_size" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.index_info"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.index_info" TO eventlogging;


--
-- Name: TABLE pg_stat_statements; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.slow_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.slow_query" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.insert_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.insert_query" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.select_query"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.select_query" TO eventlogging;


--
-- Name: TABLE "iwallet.eventlogging.table_size"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."iwallet.eventlogging.table_size" TO eventlogging;


--
-- Name: TABLE "kycProcessedSuccessfullyCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."kycProcessedSuccessfullyCount" TO eventlogging;


--
-- Name: TABLE "kycProcessedSuccessfullyCountForEachProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."kycProcessedSuccessfullyCountForEachProgramMngr" TO eventlogging;


--
-- Name: TABLE "noKycGroupLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."noKycGroupLimits" TO eventlogging;


--
-- Name: TABLE "noKycIssuerLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."noKycIssuerLimits" TO eventlogging;


--
-- Name: TABLE "noKycProgramMngrLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."noKycProgramMngrLimits" TO eventlogging;


--
-- Name: TABLE "noKycRegAuthLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."noKycRegAuthLimits" TO eventlogging;


--
-- Name: TABLE "noKycWalletTagLimits"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."noKycWalletTagLimits" TO eventlogging;


--
-- Name: TABLE pg_stat_statements_info; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public.pg_stat_statements_info TO eventlogging;


--
-- Name: TABLE "programMngrMgmtEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."programMngrMgmtEventsRepository" TO eventlogging;


--
-- Name: TABLE "programManagers"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."programManagers" TO eventlogging;


--
-- Name: TABLE "programManagersCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."programManagersCount" TO eventlogging;


--
-- Name: TABLE "regularWalletCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletCount" TO eventlogging;


--
-- Name: TABLE "regularWalletCountByProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletCountByProgramMngr" TO eventlogging;


--
-- Name: TABLE "regularWalletCreditCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletCreditCount" TO eventlogging;


--
-- Name: TABLE "regularWalletCreditedAvailableAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletCreditedAvailableAmt" TO eventlogging;


--
-- Name: TABLE "regularWalletDebitCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletDebitCount" TO eventlogging;


--
-- Name: TABLE "regularWalletDebitedAvailableAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletDebitedAvailableAmt" TO eventlogging;


--
-- Name: TABLE "regularWalletLockedAmountCredited"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletLockedAmountCredited" TO eventlogging;


--
-- Name: TABLE "regularWalletLockedAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletLockedAmt" TO eventlogging;


--
-- Name: TABLE "regularWalletPaymentProcessed"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletPaymentProcessed" TO eventlogging;


--
-- Name: TABLE "regularWalletPaymentProcessedAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletPaymentProcessedAmt" TO eventlogging;


--
-- Name: TABLE "regularWalletPaymentProcessedForEachTransferType"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletPaymentProcessedForEachTransferType" TO eventlogging;


--
-- Name: TABLE "regularWalletPaymentProcessedUnderProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletPaymentProcessedUnderProgramMngr" TO eventlogging;


--
-- Name: TABLE "regularWalletUnLockedAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletUnLockedAmt" TO eventlogging;


--
-- Name: TABLE "regularWalletUnderProgrammngrCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."regularWalletUnderProgrammngrCount" TO eventlogging;


--
-- Name: TABLE "sysAccPaymentProcessedForEachTransferType"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."sysAccPaymentProcessedForEachTransferType" TO eventlogging;


--
-- Name: TABLE "systemAccountCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountCount" TO eventlogging;


--
-- Name: TABLE "systemAccountCreditCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountCreditCount" TO eventlogging;


--
-- Name: TABLE "systemAccountCreditCountEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountCreditCountEach" TO eventlogging;


--
-- Name: TABLE "systemAccountCreditedAvailableAmtEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountCreditedAvailableAmtEach" TO eventlogging;


--
-- Name: TABLE "systemAccountDebitCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountDebitCount" TO eventlogging;


--
-- Name: TABLE "systemAccountDebitCountEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountDebitCountEach" TO eventlogging;


--
-- Name: TABLE "systemAccountDebitedAvailableAmtEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountDebitedAvailableAmtEach" TO eventlogging;


--
-- Name: TABLE "systemAccountLockedAmtCreditedEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountLockedAmtCreditedEach" TO eventlogging;


--
-- Name: TABLE "systemAccountLockedAmtEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountLockedAmtEach" TO eventlogging;


--
-- Name: TABLE "systemAccountPaymentProcessedAmt"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountPaymentProcessedAmt" TO eventlogging;


--
-- Name: TABLE "systemAccountPaymentProcessedCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountPaymentProcessedCount" TO eventlogging;


--
-- Name: TABLE "systemAccountUnderProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountUnderProgramMngr" TO eventlogging;


--
-- Name: TABLE "systemAccountUnderProgramMngrCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountUnderProgramMngrCount" TO eventlogging;


--
-- Name: TABLE "systemAccountUnlockedAmtEach"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccountUnlockedAmtEach" TO eventlogging;


--
-- Name: TABLE "systemAccounts"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemAccounts" TO eventlogging;


--
-- Name: TABLE "systemPaymentProcessedUnderProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."systemPaymentProcessedUnderProgramMngr" TO eventlogging;


--
-- Name: TABLE "totalTransferProcessed"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."totalTransferProcessed" TO eventlogging;


--
-- Name: TABLE "transferAmtProcessedForEachType"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferAmtProcessedForEachType" TO eventlogging;


--
-- Name: TABLE "transferTypeList"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferTypeList" TO eventlogging;


--
-- Name: TABLE "transferAmtProcessedForEachDefinedTransfer"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferAmtProcessedForEachDefinedTransfer" TO eventlogging;


--
-- Name: TABLE "transferProcessedAmtByProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferProcessedAmtByProgramMngr" TO eventlogging;


--
-- Name: TABLE "transferProcessedAmtTotal"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferProcessedAmtTotal" TO eventlogging;


--
-- Name: TABLE "transferProcessedForEachType"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferProcessedForEachType" TO eventlogging;


--
-- Name: TABLE "transferProcessedForEachDefinedTransfer"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferProcessedForEachDefinedTransfer" TO eventlogging;


--
-- Name: TABLE "transferProcessedUnderEachProgramMngr"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferProcessedUnderEachProgramMngr" TO eventlogging;


--
-- Name: TABLE "transferTypeCount"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."transferTypeCount" TO eventlogging;


--
-- Name: TABLE "walletCommissionEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletCommissionEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletBankingEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletBankingEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletMetaInfo"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletMetaInfo" TO eventlogging;


--
-- Name: TABLE "walletMgmtEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletMgmtEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletMgmtDomainConfig"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletMgmtDomainConfig" TO eventlogging;


--
-- Name: TABLE "walletMgmtProgramMngrDomainConfig"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletMgmtProgramMngrDomainConfig" TO eventlogging;


--
-- Name: TABLE "walletTags"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletTags" TO eventlogging;


--
-- Name: TABLE "walletTransfer.paymentsEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletTransfer.paymentsEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletTransferCbdc.paymentsEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletTransferCbdc.paymentsEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletTransferCbdcEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletTransferCbdcEventsRepository" TO eventlogging;


--
-- Name: TABLE "walletUpdatedTransfer.paymentsEventsRepository"; Type: ACL; Schema: public; Owner: -
--

GRANT ALL ON TABLE public."walletUpdatedTransfer.paymentsEventsRepository" TO eventlogging;


--
-- PostgreSQL database dump complete
--


