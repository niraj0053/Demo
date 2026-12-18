package com.integra.programMngrMgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.exception.ApplicationException;
import com.integra.common.infrastrure.exception.ApplicationExceptionRepository;
import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;

public class JDBCApplicationExceptionRepository extends JDBCAbstractRepository
		implements ApplicationExceptionRepository {
	private final String repositoryName = JDBCApplicationExceptionRepository.class.getInterfaces()[0].getSimpleName();

	public JDBCApplicationExceptionRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
			JDBCQueryExecutor jdbcQueryExecutor) {
		super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
	}

	@Override
	public void save(ApplicationException applicationException) {

		String sql = "INSERT INTO \"applicationExceptionRepository\" (defined_error_code, error_code, application_exception) "
				+ " VALUES (:defined_error_code, :error_code, :application_exception)";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("defined_error_code", applicationException.defineErrorCode());
		searchKeys.put("error_code", applicationException.errorCode());

		Map<String, Object> entity = new HashMap<>();
		entity.put("application_exception", jsonSerializer.serialize(applicationException));

		jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);

	}

	@Override
	public Boolean existsByDefinedErrorCode(String definedErrorCode) {

		String sql = "SELECT EXISTS(SELECT application_exception FROM \"applicationExceptionRepository\" " +
				" WHERE defined_error_code=:defined_error_code)";
		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("defined_error_code", definedErrorCode);

		Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);

		return exists;
	}

	@Override
	public ApplicationException findByDefinedErrorCode(String definedErrorCode) {

		String sql = "SELECT application_exception FROM \"applicationExceptionRepository\" " +
				" WHERE defined_error_code=:defined_error_code";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("defined_error_code", definedErrorCode);

		String aSerializedApplicationException = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
		ApplicationException applicationException = jsonSerializer.deserialize(aSerializedApplicationException,
				ApplicationException.class);

		return applicationException;
	}

}
