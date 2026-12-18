package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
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

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldTransactionRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * Inside one transaction, "pan" = "ABCDE1234F" is added to a person holding "State" = "KA" and the
     * caller then fails. Before the failure the new value is visible inside the transaction, which proves
     * the write really happened; after the rollback the person row is back to its original state and no
     * event remains. The update therefore joins the caller's transaction instead of committing on its own.
     */
    @Test
    void updateCustomField_whenCallerFailsAfterTheWrite_personRowIsRolledBack() {
        // the person holds State = KA; pan is defined
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the update succeeds inside the transaction, the written value is visible there, then the caller fails
        assertThatThrownBy(() -> inTransaction(() -> {
            service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));
            String inTx = applicationJdbc().queryForObject(
                    "SELECT person FROM \"personRepository\" WHERE program_mngr_id = ? AND person_id = ?", String.class, pm, person);
            assertThat(json(inTx).path("customFields").path("pan").asText()).isEqualTo("ABCDE1234F");
            throw new IllegalStateException("caller failed after the update");
        })).isInstanceOf(IllegalStateException.class).hasMessage("caller failed after the update");

        // the written value is gone and no event remains
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
