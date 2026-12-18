package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldRepository;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * JDBCCustomFieldRepository
 */
public class JDBCCustomFieldRepository
    extends JDBCAbstractRepository
    implements CustomFieldRepository {

    private final String repositoryName =
        JDBCCustomFieldRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCCustomFieldRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(CustomField customField) {
        String sql =
            "INSERT INTO \"customFieldRepository\" (custom_field_id, custom_field) " +
            "VALUES (:custom_field_id, :custom_field) ON CONFLICT(custom_field_id) DO UPDATE SET custom_field=:custom_field";

        Map<String, Object> searchKeys = new HashMap<>();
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
    public Boolean existsById(CustomFieldId customFieldId) {
        String sql =
            "SELECT EXISTS(SELECT custom_field FROM \"customFieldRepository\" WHERE custom_field_id=:custom_field_id)";

        Map<String, Object> searchKeys = new HashMap<>();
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
    public CustomField findById(CustomFieldId customFieldId) {
        String sql =
            "SELECT custom_field FROM \"customFieldRepository\" WHERE custom_field_id=:custom_field_id";
        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("custom_field_id", customFieldId.id());

        String aSerializedCustomField = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );
        CustomField systemAccount = jsonSerializer.deserialize(
            aSerializedCustomField,
            CustomField.class
        );

        return systemAccount;
    }

    @Override
    public Set<CustomField> findAll() {
        MapSqlParameterSource parameters = new MapSqlParameterSource();

        List<String> serializedCustomFields =
            this.jdbcTemplate.query(
                    "SELECT * FROM \"customFieldRepository\"",
                    parameters,
                    (rs, rowNum) -> rs.getString("custom_field")
                );

        Set<CustomField> customFields = new HashSet<>();
        for (String aSerializedCustomField : serializedCustomFields) {
            customFields.add(
                jsonSerializer.deserialize(
                    aSerializedCustomField,
                    CustomField.class
                )
            );
        }
        return customFields;
    }
}
