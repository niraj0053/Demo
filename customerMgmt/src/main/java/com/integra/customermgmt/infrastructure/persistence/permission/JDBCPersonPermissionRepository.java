package com.integra.customermgmt.infrastructure.persistence.permission;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermission;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermissionRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class JDBCPersonPermissionRepository
    extends JDBCAbstractRepository
    implements PersonPermissionRepository {

    private final String repositoryName =
        JDBCPersonPermissionRepository.class.getSimpleName();

    public JDBCPersonPermissionRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public Boolean isPermissionExists(
        String programManagerId,
        String groupId,
        String personId
    ) {
        String sql =
            "SELECT EXISTS (" +
            "SELECT 1 FROM \"personPermissionRepository\" " +
            "WHERE program_mngr_id = :program_mngr_id AND group_id = :group_id AND person_id = :person_id" +
            ")";

        Map<String, Object> params = new HashMap<>();
        params.put("program_mngr_id", programManagerId);
        params.put("group_id", groupId);
        params.put("person_id", personId);

        return jdbcTemplate.queryForObject(sql, params, Boolean.class);
    }

    @Override
    public void save(PersonPermission personPermission) {
        String sql =
            "INSERT INTO \"personPermissionRepository\" " +
            "(program_mngr_id, group_id, person_id, \"personPermission\") " +
            "VALUES (:program_mngr_id, :group_id, :person_id, :personPermission) " +
            "ON CONFLICT(program_mngr_id, group_id, person_id) DO UPDATE SET " +
            "\"personPermission\" = :personPermission";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put(
            "program_mngr_id",
            personPermission.programManagerId().id()
        );
        searchKeys.put("group_id", personPermission.groupId().id());
        searchKeys.put("person_id", personPermission.personId().id());

        Map<String, Object> entity = new HashMap<>();
        entity.put(
            "personPermission",
            jsonSerializer.serialize(personPermission)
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
    public PersonPermission findByProgramManagerIdAndGroupIdAndPersonId(
        String programManagerId,
        String groupId,
        String personId
    ) {
        String sql =
            "SELECT \"personPermission\" FROM \"personPermissionRepository\" " +
            "WHERE program_mngr_id = :program_mngr_id AND group_id = :group_id AND person_id = :person_id";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("group_id", groupId);
        searchKeys.put("person_id", personId);

        String serializedPersonPermission = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );

        return jsonSerializer.deserialize(
            serializedPersonPermission,
            PersonPermission.class
        );
    }
}
