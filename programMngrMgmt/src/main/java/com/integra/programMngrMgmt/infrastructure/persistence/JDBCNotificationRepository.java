package com.integra.programMngrMgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.notification.NotificationRepository;
import com.integra.common.serializer.JSONSerializer;

public class JDBCNotificationRepository extends JDBCAbstractRepository implements NotificationRepository {
	private final String repositoryName = JDBCNotificationRepository.class.getInterfaces()[0].getSimpleName();

	public JDBCNotificationRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
			JDBCQueryExecutor jdbcQueryExecutor) {
		super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
	}

	@Override
	public void save(String notificationId, String typeName, String notification) {

		String sql = "INSERT INTO \"notificationRepository\" (event_id, event_type, event, published) "
				+ " VALUES (:event_id, :event_type, :event, :published)";

		UUID uuid = UUID.fromString(notificationId);

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("event_id", uuid);
		searchKeys.put("event_type", typeName);

		Map<String, Object> entity = new HashMap<>();
		entity.put("event", notification);
		entity.put("published", false);

		jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);

	}

	@Override
	public String findById(final String notificationId) {
		final String sql = "SELECT event FROM \"notificationRepository\" WHERE event_id = :event_id";

		final Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("event_id", UUID.fromString(notificationId));

		return jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
	}

	@Override
	public void markPublished(final String notificationId) {
		final String sql = "UPDATE \"notificationRepository\" SET published = true WHERE event_id = :event_id";

		final Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("event_id", UUID.fromString(notificationId));

		jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, new HashMap<>(), this.repositoryName);
	}
}
