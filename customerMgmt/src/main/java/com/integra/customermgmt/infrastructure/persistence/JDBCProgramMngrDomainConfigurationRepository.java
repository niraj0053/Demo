package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfig;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigurationRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class JDBCProgramMngrDomainConfigurationRepository
    extends JDBCAbstractRepository
    implements ProgramMngrDomainConfigurationRepository {

    private final String repositoryName =
        JDBCProgramMngrDomainConfigurationRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCProgramMngrDomainConfigurationRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(ProgramMngrDomainConfig programMngrDomainConfiguration) {
        String sql =
            "INSERT INTO \"programMngrDomainConfigurationRepository\" (program_mngr_id, \"programMngrDomainConfiguration\" ) VALUES (:program_mngr_id, :programMngrDomainConfiguration) ON CONFLICT(program_mngr_id) DO UPDATE SET \"programMngrDomainConfiguration\" =:programMngrDomainConfiguration";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put(
            "program_mngr_id",
            programMngrDomainConfiguration.programManagerId().id()
        );

        Map<String, Object> entity = new HashMap<>();
        entity.put(
            "programMngrDomainConfiguration",
            jsonSerializer.serialize(programMngrDomainConfiguration)
        );

        jdbcQueryExecutor.save(
            jdbcTemplate,
            sql,
            searchKeys,
            entity,
            this.repositoryName
        );
    }

    @Override
    public Boolean isExistsByProgramMngrId(String programManagerId) {
        String sql =
            "SELECT EXISTS(SELECT program_mngr_id FROM \"programMngrDomainConfigurationRepository\" WHERE program_mngr_id=:program_mngr_id)";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);

        Boolean exists = jdbcQueryExecutor.exists(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );

        return exists;
    }

    @Override
    public ProgramMngrDomainConfig findKycConfigurationByProgramMngrId(
        String programManagerId
    ) {
        String sql =
            "SELECT \"programMngrDomainConfiguration\" FROM \"programMngrDomainConfigurationRepository\" WHERE program_mngr_id=:program_mngr_id";
        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);

        String kycConfiguration = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );
        ProgramMngrDomainConfig aKycConfiguration = jsonSerializer.deserialize(
            kycConfiguration,
            ProgramMngrDomainConfig.class
        );

        return aKycConfiguration;
    }
}
