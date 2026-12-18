package com.integra.customermgmt.integration.infrastructure.database.jdbcProgramManagerCustomFieldRepository;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;

class JdbcProgramManagerCustomFieldRepositoryConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldRepository repository;

    // ─── existsByIdAndProgramManagerId ───

    /**
     * Every database response is delayed by 6000 ms by a Toxiproxy latency toxic, longer than the 2000 ms pool connection timeout and the 3 s JDBC socket timeout. Calling existsByIdAndProgramManagerId directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent empty result. The spec defines no other exception for database faults.
     */
    @Test
    void existsByIdAndProgramManagerId_whenDatabaseAnswersAfter6000ms_throwsJdbcQueryExecutionException() throws Exception {
        // the program manager and field exist
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");

        // inject the database fault
        addDatabaseLatency(DB_LATENCY_MS);

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(pm))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);
    }

    // ─── findByProgramManagerId ───

    /**
     * MISSING-HANDLING: findByProgramManagerId calls JdbcTemplate directly instead of JDBCQueryExecutor, so a raw DataAccessException escapes. Every database response is delayed by 6000 ms by a Toxiproxy latency toxic, longer than the 2000 ms pool connection timeout and the 3 s JDBC socket timeout. Calling findByProgramManagerId directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent empty result. The spec defines no other exception for database faults.
     */
    @Test
    void findByProgramManagerId_whenDatabaseAnswersAfter6000ms_throwsJdbcQueryExecutionException() throws Exception {
        // the program manager and field exist
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");

        // inject the database fault
        addDatabaseLatency(DB_LATENCY_MS);

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.findByProgramManagerId(new ProgramManagerId(pm))));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);
    }

    // ─── save ───

    /**
     * Every database response is delayed by 6000 ms by a Toxiproxy latency toxic, longer than the 2000 ms pool connection timeout and the 3 s JDBC socket timeout. Calling save directly on the repository must fail within the 30 s guard with a
     * JDBCQueryExecutionException, the project's wrapper for data-access failures, instead of a raw Spring or driver exception or a
     * silent empty result. The spec defines no other exception for database faults.
     */
    @Test
    void save_whenDatabaseAnswersAfter6000ms_throwsJdbcQueryExecutionException() throws Exception {
        // the program manager is new
        String pm = uid("pm");
        

        // inject the database fault
        addDatabaseLatency(DB_LATENCY_MS);

        // call the repository directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() -> repository.save(ProgramManagerCustomField.create(new ProgramManagerId(pm), new CustomFieldId("pan"), "TEXT",
                "pan-name", "pan-description", false, false, "NA", Set.<String>of()).result)));

        // the fault must surface as a JDBCQueryExecutionException
        assertThat(thrown).isInstanceOf(JDBCQueryExecutionException.class);

        // no row was written
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();

        // remove the toxic before asserting through the direct connection
        healDatabaseConnection();
    }
}
