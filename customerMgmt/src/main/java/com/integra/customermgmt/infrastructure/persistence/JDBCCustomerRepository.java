package com.integra.customermgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.Customer.Customer;
import com.integra.customermgmt.domain.model.Customer.CustomerId;
import com.integra.customermgmt.domain.model.Customer.CustomerRepository;
import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.serializer.JSONSerializer;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;

/**
 * JDBCCustomerRepository
 */
public class JDBCCustomerRepository extends JDBCAbstractRepository implements CustomerRepository {
  private final String repositoryName = JDBCCustomerRepository.class.getInterfaces()[0].getSimpleName();

  public JDBCCustomerRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
      JDBCQueryExecutor jdbcQueryExecutor) {
    super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
  }

  @Override
  public void save(Customer aCustomer) {
    String sql = "INSERT INTO \"customerRepository\" (program_mngr_id, cif_number, customer_id, customer) VALUES (:program_mngr_id , :cif_number, :customer_id, :customer) "
        + "ON CONFLICT(customer_id) DO UPDATE SET customer=:customer ";

    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("program_mngr_id", aCustomer.programManagerId().id());
    searchKeys.put("cif_number", aCustomer.cifNumber().id());
    searchKeys.put("customer_id", aCustomer.customerId().id());

    Map<String, Object> entity = new HashMap<>();
    entity.put("customer", jsonSerializer.serialize(aCustomer));

    jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);
  }

  @Override
  public Customer findCustomerByCifNumber(CIFNumber aCifNumber) {

    String sql = "SELECT customer FROM \"customerRepository\" WHERE cif_number=:cif_number";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("cif_number", aCifNumber.id());

    String serializedCustomer = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
    Customer aCustomer = jsonSerializer.deserialize(serializedCustomer, Customer.class);

    return aCustomer;
  }

  @Override
  public Customer findCustomerByCustomerId(CustomerId aCustomerId) {

    String sql = "SELECT customer FROM \"customerRepository\" WHERE customer_id=:customer_id";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("customer_id", aCustomerId.id());

    String serializedCustomer = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
    Customer aCustomer = jsonSerializer.deserialize(serializedCustomer, Customer.class);

    return aCustomer;
  }

  @Override
  public Boolean existsByCustomerId(CustomerId aCustomerId) {

    String sql = "SELECT EXISTS(SELECT customer FROM \"customerRepository\" WHERE customer_id=:customer_id)";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("customer_id", aCustomerId.id());

    Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);

    return exists;
  }

  @Override
  public Boolean existsByMobile(String aMobile) {

    String sql = "SELECT EXISTS(SELECT customer FROM \"customerRepository\" WHERE customer->'mobile' ? :mobile)";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("mobile", aMobile);

    Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);

    return exists;
  }

  @Override
  public Customer findCustomerByMobile(String aMobile) {

    String sql = "SELECT customer FROM \"customerRepository\" WHERE customer->>'mobile' = :mobile";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("mobile", aMobile);

    String serializedCustomer = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
    Customer aCustomer = jsonSerializer.deserialize(serializedCustomer, Customer.class);

    return aCustomer;
  }

}
