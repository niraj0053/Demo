package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldEntityRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    // ─── Person ───

    /**
     * A person with "State" = "KA" and SK3 = "pre-sk3" is captured column by column. The update changes
     * "State" and is then made to fail at the event step, after the person row was rewritten. After the
     * rollback every column (person JSON, all eight search keys, mobile, group, CIF, broker, creation time)
     * equals the captured value, so a failed update leaves no trace on the person.
     */
    @Test
    void updateCustomField_whenFailingAfterPersonSave_restoresEveryPersonColumn() {
        // seed the person and capture its full row
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of("SK3", "pre-sk3"));
        Map<String, Object> captured = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the person save succeeds, then the outbox insert fails on the marker in the new value
        assertThatThrownBy(() -> inTransaction(() ->
                service.updateCustomField(changeCustomFieldCommand(pm, person, "State", "MH-" + FORCE_OUTBOX_FAILURE))))
                .isInstanceOf(JDBCQueryExecutionException.class);

        // every column is back to the captured value
        Map<String, Object> after = personRow(jdbc, pm, person);
        assertThat(after.keySet()).isEqualTo(captured.keySet());
        captured.forEach((column, value) -> assertThat(after.get(column)).as(column).isEqualTo(value));
    }

    // ─── Notification ───

    /**
     * Inside one transaction the update succeeds and records its CustomFieldChanged outbox row, whose id is
     * read inside the transaction; the caller then fails. After the rollback no row with that id exists, so
     * an event never survives the rollback of the change it describes.
     */
    @Test
    void updateCustomField_whenCallerFailsAfterTheEventIsRecorded_outboxRowDoesNotExist() {
        // the person holds State = KA
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the update records its event, whose id is captured inside the transaction, then the caller fails
        List<String> eventIds = new java.util.ArrayList<>();
        assertThatThrownBy(() -> inTransaction(() -> {
            service.updateCustomField(changeCustomFieldCommand(pm, person, "State", "MH"));
            eventIds.addAll(applicationJdbc().queryForList(
                    "SELECT event_id::text FROM \"notificationRepository\" WHERE event_type = ? AND position(? in event) > 0",
                    String.class, CUSTOM_FIELD_CHANGED_TYPE, "\"" + pm + "\""));
            throw new IllegalStateException("caller failed after the event");
        })).isInstanceOf(IllegalStateException.class);

        // the event existed inside the transaction and is gone after the rollback
        assertThat(eventIds).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"notificationRepository\" WHERE event_id::text = ?",
                Integer.class, eventIds.get(0))).isZero();
    }
}
