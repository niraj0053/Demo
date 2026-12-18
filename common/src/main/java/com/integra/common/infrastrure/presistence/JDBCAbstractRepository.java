package com.integra.common.infrastrure.presistence;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.serializer.JSONSerializer;

/**
 * JDBCAbstractRepository
 */
public abstract class JDBCAbstractRepository {

	protected NamedParameterJdbcTemplate jdbcTemplate;
	protected JSONSerializer jsonSerializer;
	protected JDBCQueryExecutor jdbcQueryExecutor;

	public JDBCAbstractRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
			JDBCQueryExecutor jdbcQueryExecutor) {
		this.jdbcTemplate = jdbcTemplate;
		this.jsonSerializer = jsonSerializer;
		this.jdbcQueryExecutor = jdbcQueryExecutor;
	}

}
