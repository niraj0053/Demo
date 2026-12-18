package com.integra.customermgmt.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.Merchant.Merchant;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantId;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;

/**
 * JDBCMerchantRepository
 */
public class JDBCMerchantRepository extends JDBCAbstractRepository implements MerchantRepository {
  private final String repositoryName = JDBCMerchantRepository.class.getInterfaces()[0].getSimpleName();

  public JDBCMerchantRepository(NamedParameterJdbcTemplate jdbcTemplate, JSONSerializer jsonSerializer,
      JDBCQueryExecutor jdbcQueryExecutor) {
    super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
  }

  @Override
  public void save(Merchant aMerchant) {

    String sql = "INSERT INTO \"merchantRepository\" (program_mngr_id, merchant_id, merchant) VALUES (:program_mngr_id, :merchant_id, :merchant) "
        + "ON CONFLICT(merchant_id) DO UPDATE SET merchant=:merchant ";

    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("program_mngr_id", aMerchant.programManagerId().id());
    searchKeys.put("merchant_id", aMerchant.merchantId().id());

    Map<String, Object> entity = new HashMap<>();
    entity.put("merchant", jsonSerializer.serialize(aMerchant));

    jdbcQueryExecutor.save(jdbcTemplate, sql, searchKeys, entity, this.repositoryName);
  }

  @Override
  public Merchant merchantOfId(MerchantId aMerchantId) {

    String sql = "SELECT merchant FROM \"merchantRepository\" WHERE merchant_id=:merchant_id";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("merchant_id", aMerchantId.id());

    String aSerializedWallet = jdbcQueryExecutor.find(jdbcTemplate, sql, searchKeys, this.repositoryName);
    Merchant aMerchant = jsonSerializer.deserialize(aSerializedWallet, Merchant.class);

    return aMerchant;
  }

  @Override
  public Boolean existsById(MerchantId aMerchantId) {

    String sql = "SELECT EXISTS(SELECT merchant FROM \"merchantRepository\" WHERE merchant_id=:merchant_id)";
    Map<String, Object> searchKeys = new HashMap<>();
    searchKeys.put("merchant_id", aMerchantId.id());

    Boolean exists = jdbcQueryExecutor.exists(jdbcTemplate, sql, searchKeys, this.repositoryName);

    return exists;
  }

}
