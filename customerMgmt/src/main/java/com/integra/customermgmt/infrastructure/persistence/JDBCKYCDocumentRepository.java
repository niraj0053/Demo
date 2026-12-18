package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.KYC.KYCDocument;
import com.integra.customermgmt.domain.model.KYC.KYCDocumentRepository;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * JDBCKYCDocumentRepository
 */
public class JDBCKYCDocumentRepository
    extends JDBCAbstractRepository
    implements KYCDocumentRepository {

    private final String repositoryName =
        JDBCKYCDocumentRepository.class.getInterfaces()[0].getSimpleName();

    public JDBCKYCDocumentRepository(
        NamedParameterJdbcTemplate jdbcTemplate,
        JSONSerializer jsonSerializer,
        JDBCQueryExecutor jdbcQueryExecutor
    ) {
        super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
    }

    @Override
    public KYCDocument findKYCDocumentByPersonIdAndProgramManagerId(
        PersonID aPersonId,
        ProgramManagerId programManagerId
    ) {
        String sql =
            "SELECT kyc_document FROM \"kycRepository\" WHERE person_id=:person_id AND  program_mngr_id=:program_mngr_id";
        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("person_id", aPersonId.id());
        searchKeys.put("program_mngr_id", programManagerId.id());

        String aKycDocumentSerialized = jdbcQueryExecutor.find(
            jdbcTemplate,
            sql,
            searchKeys,
            this.repositoryName
        );
        KYCDocument aKycDocument = jsonSerializer.deserialize(
            aKycDocumentSerialized,
            KYCDocument.class
        );

        return aKycDocument;
    }

    @Override
    public void save(KYCDocument aKycDocument) {
        String sql =
            "INSERT INTO \"kycRepository\" (person_id, program_mngr_id, kyc_document) VALUES (:person_id, :program_mngr_id, :kyc_document) " +
            "ON CONFLICT(person_id, program_mngr_id) DO UPDATE SET kyc_document=:kyc_document ";

        Map<String, Object> searchKeys = new HashMap<>();
        searchKeys.put("person_id", aKycDocument.personID().id());
        searchKeys.put("program_mngr_id", aKycDocument.programManagerId().id());

        Map<String, Object> entity = new HashMap<>();
        entity.put("kyc_document", jsonSerializer.serialize(aKycDocument));

        jdbcQueryExecutor.save(
            jdbcTemplate,
            sql,
            searchKeys,
            entity,
            this.repositoryName
        );
    }
}
