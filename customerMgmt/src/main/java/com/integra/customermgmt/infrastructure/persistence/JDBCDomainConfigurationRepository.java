package com.integra.customermgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;

public class JDBCDomainConfigurationRepository extends JDBCAbstractRepository implements DomainConfigurationRepository {
	private final String repositoryName = JDBCDomainConfigurationRepository.class.getInterfaces()[0].getSimpleName();

	public JDBCDomainConfigurationRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
			JDBCQueryExecutor jdbcQueryExecutor) {
		super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
	}

	@Override
	public void save(DomainConfiguration domainConfiguration) {
		String sql = "INSERT INTO public.\"domainConfigurationRepository\"(domain_configuration_id, \"domainConfiguration\") VALUES (:domain_configuration_id, :domainConfiguration) ON CONFLICT(domain_configuration_id) DO UPDATE SET \"domainConfiguration\" =:domainConfiguration";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("domain_configuration_id", domainConfiguration.domainConfigurationId().id());

		Map<String, Object> entity = new HashMap<>();
		entity.put("domainConfiguration", jsonSerializer.serialize(domainConfiguration));

		jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);
	}

	@Override
	public Boolean isExists(String domainConfigurationId) {

		String sql = "SELECT EXISTS(SELECT domain_configuration_id FROM \"domainConfigurationRepository\" WHERE domain_configuration_id=:domain_configuration_id)";

		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("domain_configuration_id", domainConfigurationId);

		Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);

		return exists;
	}

	@Override
	public DomainConfiguration findKycConfiguration(String domainConfigurationId) {

		String sql = "SELECT \"domainConfiguration\" FROM \"domainConfigurationRepository\" WHERE domain_configuration_id=:domain_configuration_id";
		Map<String, Object> searchKeys = new HashMap<>();
		searchKeys.put("domain_configuration_id", domainConfigurationId);

		String domainConfiguration = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
		DomainConfiguration aDomainConfiguration = jsonSerializer.deserialize(domainConfiguration,
				DomainConfiguration.class);

		return aDomainConfiguration;
	}
}
