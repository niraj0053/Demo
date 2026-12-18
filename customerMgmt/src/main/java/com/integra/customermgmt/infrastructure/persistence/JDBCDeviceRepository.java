package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import com.integra.customermgmt.domain.model.KYC.Person.Device.repository.DeviceRepository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.HashMap;
import java.util.Map;

public class JDBCDeviceRepository extends JDBCAbstractRepository implements DeviceRepository {

    private final String repositoryName = JDBCDeviceRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCDeviceRepository(
            NamedParameterJdbcTemplate jdbcTemplate,
            JSONSerializer jsonSerializer,
            JDBCQueryExecutor jdbcQueryExecutor) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(Device device) {
        String sql = "INSERT INTO \"deviceRepository\" (program_mngr_id, person_id, device_id, device) " +
            "VALUES (:program_mngr_id, :person_id, :device_id, :device) " +
            "ON CONFLICT(program_mngr_id, person_id) DO UPDATE SET device=:device, device_id=:device_id";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", device.programManagerId().id());
        searchKeys.put("person_id", device.personId().id());
        searchKeys.put("device_id", device.deviceId() != null ? device.deviceId().id() : null);

        Map<String, Object> entity = new HashMap<>();
        entity.put("device", jsonSerializer.serialize(device));

        jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);
    }

    @Override
    public Boolean existsByProgramManagerIdAndPersonId(String programManagerId, String personId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM \"deviceRepository\" " +
            "WHERE program_mngr_id=:program_mngr_id AND person_id=:person_id)";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("person_id", personId);

        return jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);
    }

    @Override
    public Device findByProgramManagerIdAndPersonId(String programManagerId, String personId) {
        String sql = "SELECT device FROM \"deviceRepository\" " +
            "WHERE program_mngr_id=:program_mngr_id AND person_id=:person_id";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("program_mngr_id", programManagerId);
        searchKeys.put("person_id", personId);

        String serializedDevice = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);

        if (serializedDevice == null) {
            return null;
        }

        return jsonSerializer.deserialize(serializedDevice, Device.class);
    }
}
