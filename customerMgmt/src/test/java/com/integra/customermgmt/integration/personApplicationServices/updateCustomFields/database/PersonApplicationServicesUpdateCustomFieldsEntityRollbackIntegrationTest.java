package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.list;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldsEntityRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    // ─── Person ───

    /**
     * A person with "State" = ["KA"], "city" = "Bengaluru" and SK2 = "pre-sk2" is captured column by column.
     * A request changes "State" and "city", the person is saved, and the second event then fails to be
     * written. After the rollback every column (person JSON, eight search keys, mobile, group, CIF, broker,
     * creation time) equals the captured value.
     */
    @Test
    void updateCustomFields_whenFailingAfterPersonSave_restoresEveryPersonColumn() {
        // seed the person and capture its full row
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "LIST");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", list("KA"), "city", "Bengaluru"), Map.of("SK2", "pre-sk2"));
        Map<String, Object> captured = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the save succeeds, then the second outbox insert fails on the marker
        assertThatThrownBy(() -> inTransaction(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("State", list("KA", "MH"), "city", "Mysuru-" + FORCE_OUTBOX_FAILURE)))))
                .isInstanceOf(JDBCQueryExecutionException.class);

        // every column is back to the captured value
        Map<String, Object> after = personRow(jdbc, pm, person);
        assertThat(after.keySet()).isEqualTo(captured.keySet());
        captured.forEach((column, value) -> assertThat(after.get(column)).as(column).isEqualTo(value));
    }

    // ─── Notification ───

    /**
     * Inside one transaction a request sets "State" and "city", recording two CustomFieldChanged outbox rows
     * whose ids are read inside the transaction; the caller then fails. After the rollback neither id exists,
     * so no event of the request survives.
     */
    @Test
    void updateCustomFields_whenCallerFailsAfterTheEventsAreRecorded_noOutboxRowExists() {
        // the person holds State and city
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "LIST");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", list("KA"), "city", "Bengaluru"), Map.of());
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // both events are recorded and their ids captured inside the transaction, then the caller fails
        List<String> eventIds = new ArrayList<>();
        assertThatThrownBy(() -> inTransaction(() -> {
            service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("State", list("KA", "MH"), "city", "Mysuru")));
            eventIds.addAll(applicationJdbc().queryForList(
                    "SELECT event_id::text FROM \"notificationRepository\" WHERE event_type = ? AND position(? in event) > 0",
                    String.class, CUSTOM_FIELD_CHANGED_TYPE, "\"" + pm + "\""));
            throw new IllegalStateException("caller failed after the events");
        })).isInstanceOf(IllegalStateException.class);

        // two events existed inside the transaction; neither exists after the rollback
        assertThat(eventIds).hasSize(2);
        for (String id : eventIds) {
            assertThat(jdbc.queryForObject("SELECT count(*) FROM \"notificationRepository\" WHERE event_id::text = ?",
                    Integer.class, id)).as(id).isZero();
        }
    }
}
