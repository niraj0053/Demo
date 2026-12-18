package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigurationRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class JDBCGroupDomainConfigurationRepository
    extends JDBCAbstractRepository
    implements GroupDomainConfigurationRepository {

    private final String repositoryName =
        JDBCGroupDomainConfigurationRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCGroupDomainConfigurationRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(GroupDomainConfiguration groupDomainConfiguration) {
        String sql =
            "INSERT INTO \"groupDomainConfigurationRepository\"(program_mngr_id, group_id, \"groupDomainConfiguration\") VALUES (:program_mngr_id, :group_id, :groupDomainConfiguration) ON CONFLICT(program_mngr_id, group_id) DO UPDATE SET \"groupDomainConfiguration\" =:groupDomainConfiguration";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put(
            "program_mngr_id",
            groupDomainConfiguration.programManagerId().id()
        );
        searchKeys.put("group_id", groupDomainConfiguration.groupId().id());

        Map<String, Object> entity = new HashMap<>();
        entity.put(
            "groupDomainConfiguration",
            jsonSerializer.serialize(groupDomainConfiguration)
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
    public Boolean isExistsByGroupIdAndProgramMngrId(
        String programManagerId,
        String groupId
    ) {
        String sql =
            "SELECT EXISTS(SELECT group_id FROM \"groupDomainConfigurationRepository\" WHERE program_mngr_id=:program_mngr_id AND group_id=:group_id)";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("group_id", groupId);

        Boolean exists = jdbcQueryExecutor.exists(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );

        return exists;
    }

    @Override
    public GroupDomainConfiguration findConfigurationByGroupIdAndProgramMngrId(
        String programManagerId,
        String groupId
    ) {
        String sql =
            "SELECT \"groupDomainConfiguration\" FROM \"groupDomainConfigurationRepository\" WHERE program_mngr_id=:program_mngr_id AND group_id=:group_id ";
        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("group_id", groupId);

        String kycConfiguration = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );
        GroupDomainConfiguration aKycConfiguration = jsonSerializer.deserialize(
            kycConfiguration,
            GroupDomainConfiguration.class
        );

        return aKycConfiguration;
    }

}
