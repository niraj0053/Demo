package com.integra.customermgmt.integration.infrastructure.database.jdbcCustomFieldRepository;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.globalField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedGlobalField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldRepository;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;

class JdbcCustomFieldRepositoryConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldRepository repository;

    private static CustomField newField(String fieldId) {
        return CustomField.create(new CustomFieldId(fieldId), "TEXT", fieldId + "-name", fieldId + "-description",
                false, false, "NA").result;
    }

    // ─── existsById ───

    /**
     * Every database response is delayed by 6000 ms by a Toxiproxy latency toxic, longer than the 2000 ms pool connection timeout and the 3 s JDBC socket timeout. Calling existsById directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent null or false result. The spec defines no other exception for database faults.
     */
    @Test
    void existsById_whenDatabaseAnswersAfter6000ms_throwsJdbcQueryExecutionException() throws Exception {
        // the global field definition exists
        String fieldId = uid("cf");
        seedGlobalField(jdbc, fieldId, "TEXT");

        // inject the database fault
        addDatabaseLatency(DB_LATENCY_MS);

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.existsById(new CustomFieldId(fieldId))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);

        // remove the toxic before asserting through the direct connection
        healDatabaseConnection();
    }

    // ─── save ───

    /**
     * Every database response is delayed by 6000 ms by a Toxiproxy latency toxic, longer than the 2000 ms pool connection timeout and the 3 s JDBC socket timeout. Calling save directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent null or false result. The spec defines no other exception for database faults.
     */
    @Test
    void save_whenDatabaseAnswersAfter6000ms_throwsJdbcQueryExecutionException() throws Exception {
        // the global field definition is new
        String fieldId = uid("cf");

        // inject the database fault
        addDatabaseLatency(DB_LATENCY_MS);

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.save(newField(fieldId))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);

        // no row was written
        assertThat(globalField(jdbc, fieldId)).isEmpty();
        // remove the toxic before asserting through the direct connection
        healDatabaseConnection();
    }
}
