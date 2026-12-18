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

class JdbcCustomFieldRepositoryConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldRepository repository;

    private static CustomField newField(String fieldId) {
        return CustomField.create(new CustomFieldId(fieldId), "TEXT", fieldId + "-name", fieldId + "-description",
                false, false, "NA").result;
    }

    // ─── existsById ───

    /**
     * The database connection is cut through the Toxiproxy proxy so every connection is reset. Calling existsById directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent null or false result. The spec defines no other exception for database faults.
     */
    @Test
    void existsById_whenDatabaseConnectionIsReset_throwsJdbcQueryExecutionException() throws Exception {
        // the global field definition exists
        String fieldId = uid("cf");
        seedGlobalField(jdbc, fieldId, "TEXT");

        // inject the database fault
        cutDatabaseConnection();

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.existsById(new CustomFieldId(fieldId))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);

        // the pool recovers: the same call now succeeds
        healDatabaseConnection();
        assertThat(repository.existsById(new CustomFieldId(fieldId))).isTrue();
    }

    // ─── save ───

    /**
     * The database connection is cut through the Toxiproxy proxy so every connection is reset. Calling save directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent null or false result. The spec defines no other exception for database faults.
     */
    @Test
    void save_whenDatabaseConnectionIsReset_throwsJdbcQueryExecutionException() throws Exception {
        // the global field definition is new
        String fieldId = uid("cf");

        // inject the database fault
        cutDatabaseConnection();

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.save(newField(fieldId))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);

        // no row was written
        assertThat(globalField(jdbc, fieldId)).isEmpty();

        // the pool recovers: the same call now succeeds
        healDatabaseConnection();
        repository.save(newField(fieldId));
        assertThat(globalField(jdbc, fieldId)).isPresent();
    }
}
