package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * JDBCProgramManagerCustomFieldRepository
 */
public class JDBCProgramManagerCustomFieldRepository
    extends JDBCAbstractRepository
    implements ProgramManagerCustomFieldRepository {

    private final String repositoryName =
        JDBCProgramManagerCustomFieldRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCProgramManagerCustomFieldRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(ProgramManagerCustomField customField) {
        String sql =
            "INSERT INTO \"programManagerCustomFieldRepository\" (program_mngr_id, custom_field_id, custom_field) " +
            "VALUES (:program_mngr_id, :custom_field_id, :custom_field) ON CONFLICT(program_mngr_id, custom_field_id) DO UPDATE SET custom_field=:custom_field";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", customField.programManagerId().id());
        searchKeys.put("custom_field_id", customField.customFieldId().id());

        Map<String, Object> entity = new HashMap<>();
        entity.put("custom_field", jsonSerializer.serialize(customField));

        jdbcQueryExecutor.save(
            jdbcTemplate,
            sql,
            searchKeys,
            entity,
            this.repositoryName
        );
    }

    @Override
    public Boolean existsByIdAndProgramManagerId(
        CustomFieldId customFieldId,
        ProgramManagerId programManagerId
    ) {
        String sql =
            "SELECT EXISTS(SELECT custom_field FROM \"programManagerCustomFieldRepository\" WHERE custom_field_id=:custom_field_id AND program_mngr_id=:program_mngr_id)";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId.id());
        searchKeys.put("custom_field_id", customFieldId.id());

        Boolean exists = jdbcQueryExecutor.exists(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );

        return exists;
    }

    @Override
    public ProgramManagerCustomField findByIdAndProgramManagerId(
        CustomFieldId customFieldId,
        ProgramManagerId programManagerId
    ) {
        String sql =
            "SELECT custom_field FROM \"programManagerCustomFieldRepository\" WHERE custom_field_id=:custom_field_id AND program_mngr_id=:program_mngr_id";
        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId.id());
        searchKeys.put("custom_field_id", customFieldId.id());

        String aSerializedCustomField = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );
        ProgramManagerCustomField systemAccount = jsonSerializer.deserialize(
            aSerializedCustomField,
            ProgramManagerCustomField.class
        );

        return systemAccount;
    }

    @Override
    public Set<ProgramManagerCustomField> findByProgramManagerId(
        ProgramManagerId programManagerId
    ) {
        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("program_mngr_id", programManagerId.id());

        List<String> serializedCustomFields =
            this.jdbcTemplate.query(
                    "SELECT * FROM \"programManagerCustomFieldRepository\" WHERE program_mngr_id=:program_mngr_id",
                    parameters,
                    (rs, rowNum) -> rs.getString("custom_field")
                );

        Set<ProgramManagerCustomField> customFields = new HashSet<>();
        for (String aSerializedCustomField : serializedCustomFields) {
            customFields.add(
                jsonSerializer.deserialize(
                    aSerializedCustomField,
                    ProgramManagerCustomField.class
                )
            );
        }

        return customFields;
    }
}
