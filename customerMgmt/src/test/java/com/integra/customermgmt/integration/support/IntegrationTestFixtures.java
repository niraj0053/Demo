package com.integra.customermgmt.integration.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.integra.common.domain.model.Command;
import com.integra.common.serializer.GSONSerializer;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangeCustomFeildCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonCustomFieldsCommand;
import com.integra.customermgmt.domain.model.BrokerId;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.EmailAddress;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.FullName;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.PostalAddress;
import com.integra.customermgmt.domain.model.ProgramManagerId;

/**
 * Shared seed data, snapshots and readers of the customerMgmt integration tier. Every helper works on
 * the direct (non-Toxiproxy) JdbcTemplate so it keeps working while a DB fault is injected.
 */
public final class IntegrationTestFixtures {

    /** event_type (and Kafka topic) of the CustomFieldChanged outbox rows. */
    public static final String CUSTOM_FIELD_CHANGED_TYPE =
            "com.integra.customermgmt.domain.model.KYC.Person.CustomFieldChanged";

    /** event_type of the SearchKeyChanged outbox rows written by the search-key listener path. */
    public static final String SEARCH_KEY_CHANGED_TYPE =
            "com.integra.customermgmt.domain.model.KYC.Person.SearchKeyChanged";

    /** event_type of the ProgramManagerCustomFieldCreated outbox rows written by ProgramManagerCustomFieldApplicationServices.create. */
    public static final String PM_CUSTOM_FIELD_CREATED_TYPE =
            "com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldCreated";

    /** Search-key columns of personRepository. */
    public static final List<String> SEARCH_KEY_COLUMNS = List.of("sk1", "sk2", "sk3", "sk4", "sk5", "sk6", "sk7", "sk8");

    private static final GSONSerializer SERIALIZER = new GSONSerializer();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final List<String> ALL_SEARCH_KEYS =
            List.of("SK1", "SK2", "SK3", "SK4", "SK5", "SK6", "SK7", "SK8");

    private IntegrationTestFixtures() {
    }

    // ─── ids ───

    /** Unique id with a readable prefix; every test uses its own program manager and persons. */
    public static String uid(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 12);
    }

    // ─── program-manager custom field definitions ───

    /** Seeds a non-searchable, non-unique field definition of the given data type ("TEXT" / "LIST"). */
    public static void seedPmField(JdbcTemplate jdbc, String pm, String fieldId, String dataType) {
        seedPmField(jdbc, pm, fieldId, dataType, false, false, null);
    }

    /**
     * Seeds a field definition. When searchable, the field is mapped exactly to {@code searchKey}
     * (e.g. "SK3"): the domain factory assigns the only search key not yet taken, so every other key is
     * passed as taken.
     */
    public static void seedPmField(JdbcTemplate jdbc, String pm, String fieldId, String dataType,
            boolean searchable, boolean unique, String searchKey) {
        Set<String> taken = new HashSet<>();
        if (searchable) {
            taken.addAll(ALL_SEARCH_KEYS);
            taken.remove(searchKey);
        }
        ProgramManagerCustomField field = ProgramManagerCustomField.create(
                new ProgramManagerId(pm),
                new CustomFieldId(fieldId),
                dataType,
                fieldId + "-name",
                fieldId + "-description",
                searchable,
                unique,
                searchable ? "PROGRAM_MANAGER" : "NA",
                taken).result;
        jdbc.update("INSERT INTO \"programManagerCustomFieldRepository\" (program_mngr_id, custom_field_id, custom_field) VALUES (?, ?, ?)",
                pm, fieldId, SERIALIZER.serialize(field));
    }

    /**
     * Seeds one searchable, non-unique TEXT field per given search key ("SK1" -> field "field-sk1" mapped to
     * SK1), so those keys count as taken for the program manager.
     */
    public static void seedSearchablePmFieldsOn(JdbcTemplate jdbc, String pm, String... searchKeys) {
        for (String searchKey : searchKeys) {
            seedPmField(jdbc, pm, "field-" + searchKey.toLowerCase(), "TEXT", true, false, searchKey);
        }
    }

    /** Stored definitions of the program manager as raw JSON text, keyed by custom field id. */
    public static Map<String, String> pmFieldRows(JdbcTemplate jdbc, String pm) {
        Map<String, String> rows = new LinkedHashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT custom_field_id, custom_field FROM \"programManagerCustomFieldRepository\" WHERE program_mngr_id = ? ORDER BY custom_field_id",
                pm)) {
            rows.put((String) row.get("custom_field_id"), (String) row.get("custom_field"));
        }
        return rows;
    }

    /** Stored definition of a field, or empty. */
    public static Optional<JsonNode> pmField(JdbcTemplate jdbc, String pm, String fieldId) {
        List<String> rows = jdbc.queryForList(
                "SELECT custom_field FROM \"programManagerCustomFieldRepository\" WHERE program_mngr_id = ? AND custom_field_id = ?",
                String.class, pm, fieldId);
        return rows.stream().findFirst().map(IntegrationTestFixtures::json);
    }

    /** Number of field definitions stored for the program manager. */
    public static int pmFieldCount(JdbcTemplate jdbc, String pm) {
        return jdbc.queryForObject(
                "SELECT count(*) FROM \"programManagerCustomFieldRepository\" WHERE program_mngr_id = ?", Integer.class, pm);
    }

    // ─── persons ───

    /** Seeds an active person of the program manager with the given custom fields and search-key values ("SK3" -> v). */
    public static String seedPerson(JdbcTemplate jdbc, String pm, Map<String, Object> customFields, Map<String, String> searchKeys) {
        String personId = uid("p");
        String mobile = String.valueOf(ThreadLocalRandom.current().nextLong(6_000_000_000L, 9_999_999_999L));
        Person person = Person.register(
                new FullName("Asha", "Rao"),
                new ContactInformation(
                        new EmailAddress("asha.rao@example.com"),
                        new PostalAddress("1 MG Road", "Bengaluru", "Karnataka", "560001", "IN"),
                        new MobileNumber(mobile, "91")),
                new PersonID(personId),
                new Account("123456789012", "SBIN0001234"),
                new ProgramManagerId(pm),
                new GroupId("grp-default"),
                new CIFNumber(uid("cif")),
                new HashMap<>(customFields),
                new HashMap<>(searchKeys),
                new BrokerId("na")).result;

        jdbc.update("INSERT INTO \"personRepository\" (program_mngr_id, broker_id, group_id, cif_number, person_id, mobile_number,"
                        + " sk1, sk2, sk3, sk4, sk5, sk6, sk7, sk8, person) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                pm, person.brokerId().id(), person.groupId().id(), person.cifNumber().id(), personId, mobile,
                person.getSearchKeyValue("sk1"), person.getSearchKeyValue("sk2"), person.getSearchKeyValue("sk3"),
                person.getSearchKeyValue("sk4"), person.getSearchKeyValue("sk5"), person.getSearchKeyValue("sk6"),
                person.getSearchKeyValue("sk7"), person.getSearchKeyValue("sk8"),
                SERIALIZER.serialize(person));
        return personId;
    }

    /** Seeds an active person without custom fields or search-key values. */
    public static String seedPerson(JdbcTemplate jdbc, String pm) {
        return seedPerson(jdbc, pm, Map.of(), Map.of());
    }

    /** Full stored row of a person (every column, person JSON as text), for field-by-field comparison. */
    public static Map<String, Object> personRow(JdbcTemplate jdbc, String pm, String personId) {
        return new LinkedHashMap<>(jdbc.queryForMap(
                "SELECT * FROM \"personRepository\" WHERE program_mngr_id = ? AND person_id = ?", pm, personId));
    }

    /** Full stored rows of every person of the program manager, keyed by person id. */
    public static Map<String, Map<String, Object>> personRows(JdbcTemplate jdbc, String pm) {
        Map<String, Map<String, Object>> rows = new LinkedHashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT * FROM \"personRepository\" WHERE program_mngr_id = ? ORDER BY person_id", pm)) {
            rows.put((String) row.get("person_id"), new LinkedHashMap<>(row));
        }
        return rows;
    }

    /** customFields of the stored person. */
    public static JsonNode personCustomFields(JdbcTemplate jdbc, String pm, String personId) {
        return json((String) personRow(jdbc, pm, personId).get("person")).path("customFields");
    }

    /** Value of one search-key column ("sk3") of the stored person. */
    public static String personSearchKey(JdbcTemplate jdbc, String pm, String personId, String column) {
        return (String) personRow(jdbc, pm, personId).get(column);
    }

    /** All search-key columns of the stored person. */
    public static Map<String, Object> personSearchKeys(JdbcTemplate jdbc, String pm, String personId) {
        Map<String, Object> row = personRow(jdbc, pm, personId);
        Map<String, Object> keys = new LinkedHashMap<>();
        SEARCH_KEY_COLUMNS.forEach(k -> keys.put(k, row.get(k)));
        return keys;
    }

    // ─── outbox ───

    /** One row of the notification outbox. */
    public record OutboxEvent(String eventId, String eventType, String raw, JsonNode notification, boolean published) {

        /** event.eventPayload of the notification. */
        public JsonNode payload() {
            return notification.path("event").path("eventPayload");
        }

        public String notificationId() {
            return notification.path("notificationId").asText();
        }
    }

    /** Outbox rows of the given type whose event JSON mentions the (unique) program-manager id. */
    public static List<OutboxEvent> outboxEvents(JdbcTemplate jdbc, String pm, String eventType) {
        List<OutboxEvent> events = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT event_id::text AS event_id, event_type, event, published FROM \"notificationRepository\""
                        + " WHERE event_type = ? AND position(? in event) > 0",
                eventType, "\"" + pm + "\"")) {
            String raw = (String) row.get("event");
            events.add(new OutboxEvent((String) row.get("event_id"), (String) row.get("event_type"), raw, json(raw),
                    Boolean.TRUE.equals(row.get("published"))));
        }
        return events;
    }

    /** Every outbox row (any type) whose event JSON mentions the (unique) program-manager id. */
    public static List<String> outboxEventTypes(JdbcTemplate jdbc, String pm) {
        return jdbc.queryForList(
                "SELECT event_type FROM \"notificationRepository\" WHERE position(? in event) > 0",
                String.class, "\"" + pm + "\"");
    }

    // ─── commands ───

    /** Sets the request metadata production fills in through its web aspects (required by Notification). */
    public static <C extends Command> C stamp(C command) {
        command.correlationId = UUID.randomUUID().toString();
        command.transactionId = UUID.randomUUID().toString();
        command.latitude = "12.9716";
        command.longitude = "77.5946";
        return command;
    }

    public static ChangeCustomFeildCommand changeCustomFieldCommand(String pm, String personId, String fieldId, String value) {
        return stamp(new ChangeCustomFeildCommand(pm, personId, fieldId, value));
    }

    /** Entries keep their insertion order. */
    public static ChangePersonCustomFieldsCommand changeCustomFieldsCommand(String pm, String personId, Map<String, Object> fields) {
        return stamp(new ChangePersonCustomFieldsCommand(personId, pm, new LinkedHashMap<>(fields)));
    }

    public static CreateProgramManagerCustomFieldCommand createFieldCommand(String pm, String fieldId, String dataType,
            boolean searchable, boolean unique, String description) {
        CreateProgramManagerCustomFieldCommand command = new CreateProgramManagerCustomFieldCommand();
        command.programManagerId = pm;
        command.customFieldId = fieldId;
        command.customFieldDataType = dataType;
        command.customFieldName = fieldId + "-name";
        command.customFieldDescription = description;
        command.isSearchable = searchable;
        command.isUnique = unique;
        command.searchScope = searchable ? "PROGRAM_MANAGER" : "NA";
        return stamp(command);
    }

    /** Ordered map literal (Map.of has no order). */
    public static Map<String, Object> fields(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    public static List<String> list(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    public static JsonNode json(String raw) {
        try {
            return JSON.readTree(raw);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("not JSON: " + raw, e);
        }
    }

    // ─── global custom field definitions (CustomFieldApplicationServices) ───

    /** event_type of the CustomFieldCreated outbox rows written by CustomFieldApplicationServices.create. */
    public static final String CUSTOM_FIELD_CREATED_TYPE =
            "com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldCreated";

    /** Builds a stamped global create command; the search scope is given explicitly. */
    public static com.integra.customermgmt.application.KYC.CustomField.command.CreateCustomFieldCommand createGlobalFieldCommand(
            String fieldId, String dataType, boolean searchable, boolean unique, String searchScope, String description) {
        var command = new com.integra.customermgmt.application.KYC.CustomField.command.CreateCustomFieldCommand();
        command.customFieldId = fieldId;
        command.customFieldDataType = dataType;
        command.customFieldName = fieldId + "-name";
        command.customFieldDescription = description;
        command.isSearchable = searchable;
        command.isUnique = unique;
        command.searchScope = searchScope;
        return stamp(command);
    }

    /** Seeds a non-searchable, non-unique global field definition (searchScope NA) of the given data type. */
    public static void seedGlobalField(JdbcTemplate jdbc, String fieldId, String dataType) {
        var field = com.integra.customermgmt.domain.model.KYC.CustomFields.CustomField.create(
                new CustomFieldId(fieldId), dataType, fieldId + "-name", fieldId + "-description",
                false, false, "NA").result;
        jdbc.update("INSERT INTO \"customFieldRepository\" (custom_field_id, custom_field) VALUES (?, ?)",
                fieldId, SERIALIZER.serialize(field));
    }

    /** Stored global definition of a field, or empty. */
    public static Optional<JsonNode> globalField(JdbcTemplate jdbc, String fieldId) {
        List<String> rows = jdbc.queryForList(
                "SELECT custom_field FROM \"customFieldRepository\" WHERE custom_field_id = ?", String.class, fieldId);
        return rows.stream().findFirst().map(IntegrationTestFixtures::json);
    }

    /** Raw stored JSON of every global definition whose id starts with the prefix, keyed by id. */
    public static Map<String, String> globalFieldRows(JdbcTemplate jdbc, String idPrefix) {
        Map<String, String> rows = new LinkedHashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT custom_field_id, custom_field FROM \"customFieldRepository\" WHERE custom_field_id LIKE ? ORDER BY custom_field_id",
                idPrefix + "%")) {
            rows.put((String) row.get("custom_field_id"), (String) row.get("custom_field"));
        }
        return rows;
    }
}
