package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetails;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetailsRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * JDBCBankDetailsRepository
 */
public class JDBCBankDetailsRepository
        extends JDBCAbstractRepository
        implements BankDetailsRepository {

    private final String repositoryName = JDBCBankDetailsRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCBankDetailsRepository(
            NamedParameterJdbcTemplate jdbcTemplate,
            JSONSerializer jsonSerializer,
            JDBCQueryExecutor jdbcQueryExecutor) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public void save(BankDetails bankDetails) {
        String sql = "INSERT INTO bankdetails (program_mngr_id, bank_details_id, person_id, bankdetails) " +
                "VALUES (:program_mngr_id, :bank_details_id, :person_id, :bankdetails) " +
                "ON CONFLICT (bank_details_id) DO UPDATE SET " +
                "bankdetails = EXCLUDED.bankdetails";

        Map<String, Object> params = new HashMap<>();
        params.put("program_mngr_id", bankDetails.programManagerId().id());
        params.put("bank_details_id", bankDetails.bankDetailsID().id());
        params.put("person_id", bankDetails.personID().id());
        params.put("bankdetails", jsonSerializer.serialize(bankDetails));
      

        jdbcQueryExecutor.save(
                jdbcTemplate,
                sql,
                params,
                params,
                this.repositoryName);
    }

    @Override
    public BankDetails findById(String programMngrId, String personId) {
        String sql = "SELECT bankdetails FROM bankdetails WHERE program_mngr_id = :program_mngr_id AND person_id = :person_id";

        Map<String, Object> params = new HashMap<>();
        params.put("program_mngr_id", programMngrId);
        params.put("person_id", personId);

        String bankDetailsSerialized = jdbcQueryExecutor.find(
                jdbcTemplate,
                sql,
                params,
                this.repositoryName);
        return jsonSerializer.deserialize(bankDetailsSerialized, BankDetails.class);
    }

    @Override
    public boolean existsById(String programMngrId, String personId) {
        String sql = "SELECT COUNT(*) FROM bankdetails WHERE program_mngr_id = :program_mngr_id AND person_id = :person_id";

        Map<String, Object> params = new HashMap<>();
        params.put("program_mngr_id", programMngrId);
        params.put("person_id", personId);

        Boolean exists = jdbcQueryExecutor.exists(
                jdbcTemplate,
                sql,
                params,
                this.repositoryName);
        return exists;
    }
}