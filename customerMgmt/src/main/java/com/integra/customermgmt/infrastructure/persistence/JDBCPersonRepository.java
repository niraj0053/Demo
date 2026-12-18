package com.integra.customermgmt.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCAbstractRepository;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.serializer.JSONSerializer;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.sql.Timestamp;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * JDBCPersonRepository
 */
public class JDBCPersonRepository
                extends JDBCAbstractRepository
                implements PersonRepository {

        private final int MAX_SEARCH_KEYS = 8;

        private final String repositoryName = JDBCPersonRepository.class.getInterfaces()[0].getSimpleName();

        public JDBCPersonRepository(
                        NamedParameterJdbcTemplate jdbcTemplate,
                        JSONSerializer jsonSerializer,
                        JDBCQueryExecutor jdbcQueryExecutor) {
                super(jdbcTemplate, jsonSerializer, jdbcQueryExecutor);
        }

        @Override
        public void save(Person aPerson) {
                String sql = "INSERT INTO \"personRepository\" (program_mngr_id, broker_id, group_id ,cif_number, person_id, mobile_number,createdAt,"
                                +
                                " sk1, sk2, sk3, sk4, sk5, sk6, sk7, sk8, person) " +
                                " VALUES (:program_mngr_id, :broker_id, :group_id, :cif_number," +
                                " :person_id, :mobile_number, :createdAt, :sk1, :sk2, :sk3, :sk4, :sk5, :sk6, :sk7, :sk8, :person) "
                                +
                                "ON CONFLICT(person_id, program_mngr_id) DO UPDATE SET person=:person, mobile_number=:mobile_number, group_id=:group_id,sk1=:sk1, sk2=:sk2, sk3=:sk3, sk4=:sk4, sk5=:sk5, sk6=:sk6, sk7=:sk7, sk8=:sk8";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("program_mngr_id", aPerson.programManagerId().id());
                searchKeys.put("broker_id", aPerson.brokerId().id());
                searchKeys.put("group_id", aPerson.groupId().id());
                searchKeys.put("cif_number", aPerson.cifNumber().id());
                searchKeys.put("person_id", aPerson.personID().id());
                searchKeys.put(
                                "mobile_number",
                                aPerson.contactInformation().mobileNumber().number());

                for (int i = 1; i <= MAX_SEARCH_KEYS; i++) {
                        searchKeys.put("sk" + i, aPerson.getSearchKeyValue("sk" + i));
                }
                Instant instant = Instant.parse(aPerson.createdAt());
                LocalDateTime istDateTime = instant.atZone(ZoneId.of("Asia/Kolkata")).toLocalDateTime();
                searchKeys.put("createdAt", Timestamp.valueOf(istDateTime));
                Map<String, Object> entity = new HashMap<>();
                entity.put("person", jsonSerializer.serialize(aPerson));

                jdbcQueryExecutor.save(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                entity,
                                this.repositoryName);
        }

        @Override
        public Person findPersonByCifNumber(
                        CIFNumber cifNumber,
                        ProgramManagerId programManagerId) {
                String sql = "SELECT person FROM \"personRepository\" WHERE program_mngr_id=:program_mngr_id AND cif_number=:cif_number";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("program_mngr_id", programManagerId.id());
                searchKeys.put("cif_number", cifNumber.id());

                String aSerializedPerson = jdbcQueryExecutor.find(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                this.repositoryName);
                Person aPerson = jsonSerializer.deserialize(
                                aSerializedPerson,
                                Person.class);

                return aPerson;
        }

        @Override
        public Person findByMobileNumberAndProgramManagerId(
                        MobileNumber mobileNumber,
                        ProgramManagerId programManagerId) {
                String sql = "SELECT person FROM \"personRepository\" WHERE mobile_number=:mobile_number AND program_mngr_id=:program_mngr_id";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("mobile_number", mobileNumber.number());
                searchKeys.put("program_mngr_id", programManagerId.id());

                String aSerializedPerson = jdbcQueryExecutor.find(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                this.repositoryName);
                Person aPerson = jsonSerializer.deserialize(
                                aSerializedPerson,
                                Person.class);

                return aPerson;
        }

        @Override
        public Boolean existsBymobileNumberAndProgramManagerId(
                        MobileNumber mobileNumber,
                        ProgramManagerId programManagerId) {
                String sql = "SELECT EXISTS(SELECT person FROM \"personRepository\" WHERE mobile_number=:mobile_number AND program_mngr_id=:program_mngr_id )";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("mobile_number", mobileNumber.number());
                searchKeys.put("program_mngr_id", programManagerId.id());

                Boolean exists = jdbcQueryExecutor.exists(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                this.repositoryName);

                return exists;
        }

        @Override
        public Person getPersonByPersonIDAndProgramManagerId(
                        PersonID personID,
                        ProgramManagerId programManagerId) {
                String sql = "SELECT person FROM \"personRepository\" WHERE person_id=:person_id AND program_mngr_id=:program_mngr_id";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("person_id", personID.id());
                searchKeys.put("program_mngr_id", programManagerId.id());

                String aSerializedPerson = jdbcQueryExecutor.find(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                this.repositoryName);
                Person aPerson = jsonSerializer.deserialize(
                                aSerializedPerson,
                                Person.class);

                return aPerson;
        }

        @Override
        public Boolean existsByProgramManagerIdAndSearchKey(
                        String programManagerId,
                        String searchKey,
                        String searchKeyValue) {
                final String SQL = String.format(
                                "SELECT EXISTS(SELECT 1 FROM \"personRepository\" WHERE " +
                                                " program_mngr_id = :programManagerId AND %s = :searchKeyValue)",
                                searchKey);

                Map<String, Object> params = new HashMap<>();
                params.put("programManagerId", programManagerId);
                params.put("searchKeyValue", searchKeyValue);

                Boolean exists = jdbcQueryExecutor.exists(
                                jdbcTemplate,
                                SQL,
                                params,
                                this.repositoryName);

                return exists;
        }

        @Override
        public Boolean existsByProgramManagerIdAndSearchKeyExcludingPerson(
                        String programManagerId,
                        String searchKey,
                        String searchKeyValue,
                        String excludePersonId) {
                final String SQL = String.format(
                                "SELECT EXISTS(SELECT 1 FROM \"personRepository\" WHERE " +
                                                " program_mngr_id = :programManagerId " +
                                                " AND %s = :searchKeyValue " +
                                                " AND person_id != :excludePersonId)",
                                searchKey);

                Map<String, Object> params = new HashMap<>();
                params.put("programManagerId", programManagerId);
                params.put("searchKeyValue", searchKeyValue);
                params.put("excludePersonId", excludePersonId);

                Boolean exists = jdbcQueryExecutor.exists(
                                jdbcTemplate,
                                SQL,
                                params,
                                this.repositoryName);

                return exists;
        }

        @Override
        public Boolean existsByProgramManagerIdAndPersonId(
                        String programManagerId,
                        String personId) {
                final String SQL = "SELECT EXISTS(SELECT 1 FROM \"personRepository\" WHERE " +
                                " program_mngr_id = :program_mngr_id AND person_id = :person_id)";

                Map<String, Object> params = new HashMap<>();
                params.put("program_mngr_id", programManagerId);
                params.put("person_id", personId);

                Boolean exists = jdbcQueryExecutor.exists(
                                jdbcTemplate,
                                SQL,
                                params,
                                this.repositoryName);

                return exists;
        }

        @Override
        public Person getPersonByPersonIDAndProgramManagerId(
                        String personID,
                        String programManagerId) {
                String sql = "SELECT person FROM \"personRepository\" WHERE person_id=:person_id AND program_mngr_id=:program_mngr_id";

                Map<String, Object> searchKeys = new HashMap<>();
                searchKeys.put("person_id", personID);
                searchKeys.put("program_mngr_id", programManagerId);

                String aSerializedPerson = jdbcQueryExecutor.find(
                                jdbcTemplate,
                                sql,
                                searchKeys,
                                this.repositoryName);
                Person aPerson = jsonSerializer.deserialize(
                                aSerializedPerson,
                                Person.class);

                return aPerson;
        }

        @Override
        public Boolean existsByProgramManagerIdAndCifNumber(String programManagerId, String cifNumber) {
                final String SQL = "SELECT EXISTS(SELECT 1 FROM \"personRepository\" WHERE " +
                                " program_mngr_id = :program_mngr_id AND cif_number = :cif_number)";

                Map<String, Object> params = new HashMap<>();
                params.put("program_mngr_id", programManagerId);
                params.put("cif_number", cifNumber);

                Boolean exists = jdbcQueryExecutor.exists(
                                jdbcTemplate,
                                SQL,
                                params,
                                this.repositoryName);

                return exists;
        }

}
