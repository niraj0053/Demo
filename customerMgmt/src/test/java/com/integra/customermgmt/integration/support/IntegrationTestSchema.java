package com.integra.customermgmt.integration.support;

/**
 * Schema of the integration tier: the tables, primary keys and indexes of
 * {@code infrastructure/db/db-scripts/customerMgmt/customerMgmt_dump_v8.sql}, without the parts a plain
 * JDBC connection cannot run (CREATE DATABASE, \connect, role creation, the pg_stat_statements
 * extension, monitoring views and the Debezium publication). The scripts under
 * {@code src/main/resources/db/migration} are applied on top of it by {@link AbstractIntegrationTest}.
 *
 * {@link #OUTBOX_FAILURE_TRIGGER} is test-only: a BEFORE INSERT trigger on the outbox table that raises
 * when the serialized event contains {@link #FORCE_OUTBOX_FAILURE}. It lets atomicity / rollback tests
 * make the method's last step (publishing its event) fail after its own writes, without mocking the
 * publisher and without touching production code.
 */
public final class IntegrationTestSchema {

    /** Marker that makes the outbox insert of an event fail when it appears anywhere in the event JSON. */
    public static final String FORCE_OUTBOX_FAILURE = "IT_FORCE_OUTBOX_FAILURE";

    private IntegrationTestSchema() {
    }

    public static final String DDL = """
            CREATE TABLE public."applicationExceptionRepository" (
                defined_error_code character varying NOT NULL,
                error_code character varying NOT NULL,
                application_exception character varying NOT NULL
            );

            CREATE TABLE public.bankdetails (
                program_mngr_id character varying NOT NULL,
                bank_details_id character varying NOT NULL,
                person_id character varying NOT NULL,
                bankdetails character varying NOT NULL
            );

            CREATE TABLE public."customFieldRepository" (
                custom_field_id character varying NOT NULL,
                custom_field character varying NOT NULL
            );

            CREATE TABLE public."customerRepository" (
                cif_number character varying NOT NULL,
                customer_id character varying NOT NULL,
                customer character varying NOT NULL,
                program_mngr_id character varying NOT NULL
            );

            CREATE TABLE public."deviceRepository" (
                program_mngr_id character varying NOT NULL,
                person_id character varying NOT NULL,
                device_id character varying NOT NULL,
                device character varying NOT NULL,
                createdat timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
            );

            CREATE TABLE public."domainConfigurationRepository" (
                domain_configuration_id character varying NOT NULL,
                "domainConfiguration" character varying NOT NULL
            );

            CREATE TABLE public."groupDomainConfigurationRepository" (
                program_mngr_id character varying NOT NULL,
                group_id character varying NOT NULL,
                "groupDomainConfiguration" character varying NOT NULL
            );

            CREATE TABLE public."groupPermissionRepository" (
                program_mngr_id character varying NOT NULL,
                group_id character varying NOT NULL,
                "groupPermission" character varying NOT NULL
            );

            CREATE TABLE public."groupRepository" (
                program_mngr_id character varying NOT NULL,
                group_id character varying NOT NULL,
                "group" character varying NOT NULL
            );

            CREATE TABLE public."kycRepository" (
                person_id character varying NOT NULL,
                program_mngr_id character varying NOT NULL,
                kyc_document character varying NOT NULL
            );

            CREATE TABLE public."merchantRepository" (
                merchant_id character varying NOT NULL,
                merchant character varying NOT NULL,
                program_mngr_id character varying NOT NULL,
                created_at timestamp without time zone DEFAULT now()
            );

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

            CREATE TABLE public."personPermissionRepository" (
                program_mngr_id character varying NOT NULL,
                group_id character varying NOT NULL,
                person_id character varying NOT NULL,
                "personPermission" character varying NOT NULL
            );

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

            CREATE TABLE public."programManagerCustomFieldRepository" (
                program_mngr_id character varying NOT NULL,
                custom_field_id character varying NOT NULL,
                custom_field character varying NOT NULL
            );

            CREATE TABLE public."programMngrDomainConfigurationRepository" (
                program_mngr_id character varying NOT NULL,
                "programMngrDomainConfiguration" character varying NOT NULL
            );

            ALTER TABLE ONLY public."applicationExceptionRepository"
                ADD CONSTRAINT "applicationExceptionRepository_pkey" PRIMARY KEY (defined_error_code);
            ALTER TABLE ONLY public.bankdetails
                ADD CONSTRAINT bankdetails_pkey PRIMARY KEY (bank_details_id);
            ALTER TABLE ONLY public."customFieldRepository"
                ADD CONSTRAINT "customFieldRepository_pkey" PRIMARY KEY (custom_field_id);
            ALTER TABLE ONLY public."customerRepository"
                ADD CONSTRAINT "customerRepository_customer_id_key" UNIQUE (customer_id);
            ALTER TABLE ONLY public."customerRepository"
                ADD CONSTRAINT "customerRepository_pkey" PRIMARY KEY (cif_number);
            ALTER TABLE ONLY public."deviceRepository"
                ADD CONSTRAINT "deviceRepository_pkey" PRIMARY KEY (program_mngr_id, person_id);
            ALTER TABLE ONLY public."domainConfigurationRepository"
                ADD CONSTRAINT "domainConfigurationRepository_pkey" PRIMARY KEY (domain_configuration_id);
            ALTER TABLE ONLY public."groupDomainConfigurationRepository"
                ADD CONSTRAINT "groupDomainConfigurationRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);
            ALTER TABLE ONLY public."groupPermissionRepository"
                ADD CONSTRAINT "groupPermissionRepository_pkey" PRIMARY KEY (program_mngr_id, group_id);
            ALTER TABLE ONLY public."groupRepository"
                ADD CONSTRAINT "groupRepository_pkey" PRIMARY KEY (group_id, program_mngr_id);
            ALTER TABLE ONLY public."kycRepository"
                ADD CONSTRAINT "kycRepository_pkey" PRIMARY KEY (person_id, program_mngr_id);
            ALTER TABLE ONLY public."merchantRepository"
                ADD CONSTRAINT "merchantRepository_pkey" PRIMARY KEY (merchant_id);
            ALTER TABLE ONLY public."notificationRepository"
                ADD CONSTRAINT "notificationRepository_pkey" PRIMARY KEY (event_id);
            ALTER TABLE ONLY public."personPermissionRepository"
                ADD CONSTRAINT "personPermissionRepository_pkey" PRIMARY KEY (program_mngr_id, group_id, person_id);
            ALTER TABLE ONLY public."personRepository"
                ADD CONSTRAINT "personRepository_pkey" PRIMARY KEY (person_id, program_mngr_id);
            ALTER TABLE ONLY public."programManagerCustomFieldRepository"
                ADD CONSTRAINT "programManagerCustomFieldRepository_pkey" PRIMARY KEY (custom_field_id, program_mngr_id);
            ALTER TABLE ONLY public."programMngrDomainConfigurationRepository"
                ADD CONSTRAINT "programMngrDomainConfigurationRepository_pkey" PRIMARY KEY (program_mngr_id);
            ALTER TABLE ONLY public."deviceRepository"
                ADD CONSTRAINT uq_device_id UNIQUE (device_id);

            CREATE INDEX idx_mobile_number ON public."personRepository" USING btree (mobile_number);
            CREATE INDEX idx_program_mngr_id_cif_number ON public."personRepository" USING btree (program_mngr_id, cif_number);
            CREATE INDEX idx_program_mngr_id_group_id ON public."personRepository" USING btree (program_mngr_id, group_id);
            CREATE INDEX idx_sk1 ON public."personRepository" USING btree (sk1);
            CREATE INDEX idx_sk2 ON public."personRepository" USING btree (sk2);
            CREATE INDEX idx_sk3 ON public."personRepository" USING btree (sk3);
            CREATE INDEX idx_sk4 ON public."personRepository" USING btree (sk4);
            CREATE INDEX idx_sk5 ON public."personRepository" USING btree (sk5);
            CREATE INDEX idx_sk6 ON public."personRepository" USING btree (sk6);
            CREATE INDEX idx_sk7 ON public."personRepository" USING btree (sk7);
            CREATE INDEX idx_sk8 ON public."personRepository" USING btree (sk8);
            """;

    public static final String OUTBOX_FAILURE_TRIGGER = """
            CREATE OR REPLACE FUNCTION public.it_force_outbox_failure() RETURNS trigger AS $$
            BEGIN
                IF NEW.event LIKE '%%%1$s%%' THEN
                    RAISE EXCEPTION 'integration test: forced outbox failure';
                END IF;
                RETURN NEW;
            END
            $$ LANGUAGE plpgsql;

            CREATE TRIGGER it_force_outbox_failure
                BEFORE INSERT ON public."notificationRepository"
                FOR EACH ROW EXECUTE FUNCTION public.it_force_outbox_failure();
            """.formatted(FORCE_OUTBOX_FAILURE);
}
