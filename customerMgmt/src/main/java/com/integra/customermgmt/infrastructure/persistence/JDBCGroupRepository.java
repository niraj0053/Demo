package com.integra.customermgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.Group.Group;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Group.GroupRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;

public class JDBCGroupRepository extends JDBCAbstractRepository implements GroupRepository {
	private final String repositoryName = JDBCGroupRepository.class.getInterfaces()[0].getSimpleName();

	public JDBCGroupRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
			JDBCQueryExecutor jdbcQueryExecutor) {
		super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
	}

	@Override
	public void save(Group group) {
		String sql = "INSERT INTO \"groupRepository\" (program_mngr_id, group_id, \"group\") VALUES (:program_mngr_id, :group_id, :group) ON CONFLICT(program_mngr_id, group_id) DO UPDATE SET \"group\"=:group";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("program_mngr_id", group.programManagerId().id());
		searchKeys.put("group_id", group.groupId().id());

		Map<String, Object> entity = new HashMap<>();
		entity.put("group", jsonSerializer.serialize(group));

		jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);

	}

	@Override
	public Boolean existsByGroupIdAndProgramMngrId(GroupId groupId, ProgramManagerId programManagerId) {
		String sql = "SELECT EXISTS(SELECT 'group' FROM \"groupRepository\" WHERE program_mngr_id=:program_mngr_id AND group_id=:group_id)";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("program_mngr_id", programManagerId.id());
		searchKeys.put("group_id", groupId.id());

		Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);
		return exists;
	}

	@Override
	public Group getGroup(GroupId groupId) {
		String sql = "SELECT \"group\" FROM \"groupRepository\" WHERE group_id=:group_id";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("group_id", groupId.id());

		String aSerializedGroup = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
		Group aGroup = jsonSerializer.deserialize(aSerializedGroup, Group.class);

		return aGroup;
	}

}
