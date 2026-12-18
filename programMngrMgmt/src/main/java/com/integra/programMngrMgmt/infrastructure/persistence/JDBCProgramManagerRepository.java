package com.integra.programMngrMgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManager;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerId;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerRepository;

/**
 * JDBCProgramManagerRepository
 */
public class JDBCProgramManagerRepository extends JDBCAbstractRepository implements ProgramManagerRepository {
  private final String repositoryName = JDBCProgramManagerRepository.class.getInterfaces()[0].getSimpleName();

  public JDBCProgramManagerRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
      JDBCQueryExecutor jdbcQueryExecutor) {
    super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
  }

  @Override
  public ProgramManager programManagerOfId(ProgramManagerId aProgramManagerId) {

    String sql = "SELECT value FROM \"ProgramMngrRepository\" WHERE program_mngr_id=:program_mngr_id";

    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("program_mngr_id", aProgramManagerId.id());

    String aSerializedProgramManager = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
    ProgramManager aProgramManager = jsonSerializer.deserialize(aSerializedProgramManager, ProgramManager.class);

    return aProgramManager;
  }

  @Override
  public void save(ProgramManager aProgramManager) {

    String sql = "INSERT INTO \"ProgramMngrRepository\" (program_mngr_id, value) VALUES (:program_mngr_id, :value) "
        + "ON CONFLICT(program_mngr_id) DO UPDATE SET value=:value ";

    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("program_mngr_id", aProgramManager.programManagerId().id());

    Map<String, Object> entity = new HashMap<>();
    entity.put("value", jsonSerializer.serialize(aProgramManager));

    jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);

  }

  @Override
  public Boolean existsById(ProgramManagerId aProgramManagerId) {

    String sql = "SELECT EXISTS(SELECT program_mngr_id FROM \"ProgramMngrRepository\" "
        + " WHERE program_mngr_id=:program_mngr_id)";

    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("program_mngr_id", aProgramManagerId.id());

    Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);
    return exists;
  }

}
