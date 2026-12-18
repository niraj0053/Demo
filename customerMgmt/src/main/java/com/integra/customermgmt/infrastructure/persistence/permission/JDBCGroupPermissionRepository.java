package com.integra.customermgmt.infrastructure.persistence.permission;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermission;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermissionRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class JDBCGroupPermissionRepository
    extends JDBCAbstractRepository
    implements GroupPermissionRepository {

    private final String repositoryName =
        JDBCGroupPermissionRepository.class.getSimpleName();

    public JDBCGroupPermissionRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public Boolean isPermissionExists(String programManagerId, String groupId) {
        String sql =
            "SELECT EXISTS (" +
            "SELECT 1 FROM \"groupPermissionRepository\" " +
            "WHERE program_mngr_id = :program_mngr_id AND group_id = :group_id" +
            ")";

        Map<String, Object> params = new HashMap<>();
        params.put("program_mngr_id", programManagerId);
        params.put("group_id", groupId);

        return jdbcTemplate.queryForObject(sql, params, Boolean.class);
    }

    @Override
    public void save(GroupPermission groupPermission) {
        String sql =
            "INSERT INTO \"groupPermissionRepository\" " +
            "(program_mngr_id, group_id, \"groupPermission\") " +
            "VALUES (:program_mngr_id, :group_id, :groupPermission) " +
            "ON CONFLICT(program_mngr_id, group_id) DO UPDATE SET " +
            "\"groupPermission\" = :groupPermission";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put(
            "program_mngr_id",
            groupPermission.programManagerId().id()
        );
        searchKeys.put("group_id", groupPermission.groupId().id());

        Map<String, Object> entity = new HashMap<>();
        entity.put(
            "groupPermission",
            jsonSerializer.serialize(groupPermission)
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
    public GroupPermission findByProgramManagerIdAndGroupId(
        String programManagerId,
        String groupId
    ) {
        String sql =
            "SELECT \"groupPermission\" FROM \"groupPermissionRepository\" " +
            "WHERE program_mngr_id = :program_mngr_id AND group_id = :group_id";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("group_id", groupId);

        String serializedGroupPermission = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );

        return jsonSerializer.deserialize(
            serializedGroupPermission,
            GroupPermission.class
        );
    }
}
