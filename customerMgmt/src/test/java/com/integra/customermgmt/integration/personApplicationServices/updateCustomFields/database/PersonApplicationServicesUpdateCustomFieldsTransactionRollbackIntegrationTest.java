package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.json;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.JsonNode;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldsTransactionRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * Inside one transaction a request sets "pan" = "ABCDE1234F" and "city" = "Mysuru" on a person holding
     * "city" = "Bengaluru", and the caller then fails. Both new values are visible inside the transaction,
     * proving the save happened; after the rollback the person row is back to its original state and no
     * event remains.
     */
    @Test
    void updateCustomFields_whenCallerFailsAfterTheWrite_personRowIsRolledBack() {
        // pan and city are defined; the person holds city = Bengaluru
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("city", "Bengaluru"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the update succeeds inside the transaction, both values are visible there, then the caller fails
        assertThatThrownBy(() -> inTransaction(() -> {
            service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")));
            JsonNode inTx = json(applicationJdbc().queryForObject(
                    "SELECT person FROM \"personRepository\" WHERE program_mngr_id = ? AND person_id = ?", String.class, pm, person))
                    .path("customFields");
            assertThat(inTx.path("pan").asText()).isEqualTo("ABCDE1234F");
            assertThat(inTx.path("city").asText()).isEqualTo("Mysuru");
            throw new IllegalStateException("caller failed after the update");
        })).isInstanceOf(IllegalStateException.class).hasMessage("caller failed after the update");

        // the written values are gone and no event remains
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
