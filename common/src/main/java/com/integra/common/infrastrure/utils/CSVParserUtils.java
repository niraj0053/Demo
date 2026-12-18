package com.integra.common.infrastrure.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.integra.common.domain.model.Command;
import com.integra.common.infrastrure.GeoLocation.GeoLocation;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CSVParserUtils {

    private final GeoLocation geoLocation;
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    public <T extends Command> BulkProcessResult<T> processCsv(
            MultipartFile file,
            Class<T> commandClass,
            Function<T, String> processor) {
        
        CsvData data = readCsv(file);
        List<String> requiredHeaders = getRequiredHeaders(commandClass);
        validateRequiredHeaders(data.headers, requiredHeaders);
        List<T> commands = mapToCommands(data.records, commandClass);
        List<CompletableFuture<RowResult>> futures = submitTasks(commands, processor);
        List<RowResult> results = collectResults(futures);
        return buildBulkResult(results);
    }

    private CsvData readCsv(MultipartFile file) {
        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .setIgnoreEmptyLines(true)
                    .build();
            try (CSVParser parser = new CSVParser(reader, format)) {
                Set<String> headers = parser.getHeaderMap().keySet();
                List<CSVRecord> records = parser.getRecords();
                return new CsvData(headers, records);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse CSV", e);
        }
    }

    private List<String> getRequiredHeaders(Class<?> commandClass) {
        List<String> headers = new ArrayList<>();
        Field[] fields = commandClass.getDeclaredFields();
        
        for (Field field : fields) {
            String fieldName = field.getName();
            if (!isBaseCommandField(fieldName)) {
                headers.add(fieldName);
            }
        }
        return headers;
    }

    private boolean isBaseCommandField(String fieldName) {
        return fieldName.equals("correlationId") || 
               fieldName.equals("transactionId") || 
               fieldName.equals("clientIpAddress") ||
               fieldName.equals("latitude") || 
               fieldName.equals("longitude");
    }

    private void validateRequiredHeaders(Set<String> csvHeaders, List<String> requiredHeaders) {
        Set<String> missing = new HashSet<>();
        for (String required : requiredHeaders) {
            if (!hasMatchingHeader(csvHeaders, required)) {
                missing.add(required);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing required CSV headers: " + String.join(", ", missing));
        }
    }

    private boolean hasMatchingHeader(Set<String> csvHeaders, String required) {
        // Check for direct field match
        if (csvHeaders.stream().anyMatch(h -> h.equalsIgnoreCase(required))) {
            return true;
        }
        
        // Check for Map field pattern (e.g., customFields.upi, customFields.narration)
        String mapPattern = required.toLowerCase() + ".";
        return csvHeaders.stream().anyMatch(h -> h.toLowerCase().startsWith(mapPattern));
    }

    private <T extends Command> List<T> mapToCommands(List<CSVRecord> records, Class<T> commandClass) {
        return records.stream()
                .map(record -> mapToCommand(record, commandClass))
                .collect(Collectors.toList());
    }

    private <T extends Command> T mapToCommand(CSVRecord record, Class<T> commandClass) {
        try {
            T command = commandClass.getDeclaredConstructor().newInstance();
            fillBaseFields(command, record);
            fillCommandFields(command, record);
            applyGeoFields(command, record);
            return command;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create command instance", e);
        }
    }

    private void fillBaseFields(Command command, CSVRecord record) {
        // Base fields are handled by AOP aspects
        command.correlationId = null; // Will be generated by aspect
        command.transactionId = null; // Will be generated by aspect
    }

    private <T extends Command> void fillCommandFields(T command, CSVRecord record) {
        Field[] fields = command.getClass().getDeclaredFields();
        
        for (Field field : fields) {
            if (isBaseCommandField(field.getName())) {
                continue;
            }
            
            if (isMapField(field)) {
                fillMapField(command, field, record);
            } else {
                String value = getCsvValue(record, field.getName());
                if (value != null) {
                    setFieldValue(command, field, value);
                }
            }
        }
    }

    private boolean isMapField(Field field) {
        return Map.class.isAssignableFrom(field.getType());
    }

    private <T extends Command> void fillMapField(T command, Field field, CSVRecord record) {
        Map<String, Object> mapData = extractMapData(record, field.getName());
        if (!mapData.isEmpty()) {
            setMapFieldValue(command, field, mapData);
        }
    }

    private Map<String, Object> extractMapData(CSVRecord record, String fieldName) {
        Map<String, Object> mapData = new HashMap<>();
        String fieldPrefix = fieldName.toLowerCase() + ".";
        ObjectMapper mapper = new ObjectMapper();

        for (Map.Entry<String, String> entry : record.toMap().entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            if (isValidMapEntry(key, value, fieldPrefix)) {
                String subKey = key.substring(fieldPrefix.length());
                Object parsedValue = parseJsonValue(mapper, value);
                mapData.put(subKey, parsedValue);
            }
        }
        return mapData;
    }

    private boolean isValidMapEntry(String key, String value, String fieldPrefix) {
        return key != null && value != null && !value.isBlank() && 
               key.toLowerCase().startsWith(fieldPrefix);
    }

    private Object parseJsonValue(ObjectMapper mapper, String value) {
        try {
            return mapper.readValue(value, Object.class);
        } catch (Exception ignore) {
            return value;
        }
    }

    private <T extends Command> void setMapFieldValue(T command, Field field, Map<String, Object> mapData) {
        try {
            String setterName = "set" + capitalizeFirst(field.getName());
            Method setter = command.getClass().getMethod(setterName, Map.class);
            setter.invoke(command, mapData);
        } catch (Exception e) {
            try {
                field.setAccessible(true);
                field.set(command, mapData);
            } catch (Exception ex) {
                throw new RuntimeException("Failed to set map field: " + field.getName(), ex);
            }
        }
    }

    private void applyGeoFields(Command command, CSVRecord record) {
        setGeoFieldsFromCsv(command, record);
        enrichMissingGeoFields(command);
    }

    private void setGeoFieldsFromCsv(Command command, CSVRecord record) {
        command.latitude = getCsvValue(record, "latitude");
        command.longitude = getCsvValue(record, "longitude");
        command.clientIpAddress = getCsvValue(record, "clientIpAddress");
    }

    private void enrichMissingGeoFields(Command command) {
        if (command.latitude == null || command.longitude == null || command.clientIpAddress == null) {
            try {
                HttpServletRequest request = getHttpServletRequest();
                geoLocation.assignGeoLocation(request, command);
            } catch (Exception e) {
                applyDefaultGeoFields(command);
            }
        }
    }

    private HttpServletRequest getHttpServletRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        return attrs.getRequest();
    }

    private void applyDefaultGeoFields(Command command) {
        if (command.latitude == null) command.latitude = "0.0";
        if (command.longitude == null) command.longitude = "0.0";
        if (command.clientIpAddress == null) command.clientIpAddress = "0.0.0.0";
    }

    private void setFieldValue(Object command, Field field, String value) {
        try {
            setValueViaMethod(command, field, value);
        } catch (Exception e) {
            setValueViaField(command, field, value);
        }
    }

    private void setValueViaMethod(Object command, Field field, String value) throws Exception {
        String setterName = "set" + capitalizeFirst(field.getName());
        Method setter = command.getClass().getMethod(setterName, String.class);
        setter.invoke(command, value);
    }

    private void setValueViaField(Object command, Field field, String value) {
        try {
            field.setAccessible(true);
            field.set(command, value);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to set field value: " + field.getName(), ex);
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private String getCsvValue(CSVRecord record, String key) {
        Map<String, String> map = record.toMap();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
                String value = entry.getValue();
                return value != null ? value.trim() : null;
            }
        }
        return null;
    }

    private <T extends Command> List<CompletableFuture<RowResult>> submitTasks(
            List<T> commands, 
            Function<T, String> processor) {
        
        return commands.stream()
                .map(command -> CompletableFuture.supplyAsync(() -> executeCommand(command, processor), executorService))
                .collect(Collectors.toList());
    }

    private <T extends Command> RowResult executeCommand(T command, Function<T, String> processor) {
        try {
            String identifier = processor.apply(command);
            return new RowResult(identifier, "SUCCESS", null, command.correlationId, command.transactionId, 
                    command.latitude, command.longitude, command.clientIpAddress);
        } catch (Exception e) {
            String identifier = extractIdentifier(command);
            return new RowResult(identifier, "FAILED", e.getMessage(), command.correlationId, command.transactionId, 
                    command.latitude, command.longitude, command.clientIpAddress);
        }
    }

    private <T extends Command> String extractIdentifier(T command) {
        List<String> identifierFields = findPotentialIdentifierFields(command.getClass());
        
        for (String fieldName : identifierFields) {
            String identifier = tryGetIdentifierViaGetter(command, fieldName);
            if (identifier != null) return identifier;
            
            identifier = tryGetIdentifierViaField(command, fieldName);
            if (identifier != null) return identifier;
        }
        return generateFallbackIdentifier(command);
    }

    private List<String> findPotentialIdentifierFields(Class<?> commandClass) {
        List<String> identifierFields = new ArrayList<>();
        Field[] fields = commandClass.getDeclaredFields();
        
        for (Field field : fields) {
            String fieldName = field.getName().toLowerCase();
            if (isLikelyIdentifierField(fieldName)) {
                identifierFields.add(field.getName());
            }
        }
        
        if (identifierFields.isEmpty()) {
            addCommonIdentifierPatterns(identifierFields, fields);
        }
        
        return identifierFields;
    }

    private boolean isLikelyIdentifierField(String fieldName) {
        return fieldName.contains("id") || 
               fieldName.equals("email") ||
               fieldName.equals("emailaddress") ||
               fieldName.contains("number") ||
               fieldName.contains("code");
    }

    private void addCommonIdentifierPatterns(List<String> identifierFields, Field[] fields) {
        for (Field field : fields) {
            String fieldName = field.getName();
            if (String.class.equals(field.getType()) && 
                !isBaseCommandField(fieldName) && 
                fieldName.length() > 2) {
                identifierFields.add(fieldName);
            }
        }
    }

    private <T extends Command> String generateFallbackIdentifier(T command) {
        return command.getClass().getSimpleName() + "_" + 
               System.currentTimeMillis() % 10000;
    }

    private <T extends Command> String tryGetIdentifierViaGetter(T command, String fieldName) {
        try {
            Method getter = command.getClass().getMethod("get" + capitalizeFirst(fieldName));
            Object value = getter.invoke(command);
            return value != null ? value.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private <T extends Command> String tryGetIdentifierViaField(T command, String fieldName) {
        try {
            Field field = command.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(command);
            return value != null ? value.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private List<RowResult> collectResults(List<CompletableFuture<RowResult>> futures) {
        return futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }

    private <T extends Command> BulkProcessResult<T> buildBulkResult(List<RowResult> results) {
        int successCount = calculateSuccessCount(results);
        int failureCount = results.size() - successCount;
        
        return new BulkProcessResult<>(
                results.size(),
                successCount,
                failureCount,
                results
        );
    }

    private int calculateSuccessCount(List<RowResult> results) {
        return (int) results.stream().filter(r -> "SUCCESS".equals(r.status)).count();
    }

    // Data classes
    public static final class CsvData {
        final Set<String> headers;
        final List<CSVRecord> records;
        
        CsvData(Set<String> headers, List<CSVRecord> records) {
            this.headers = headers;
            this.records = records;
        }
    }

    public static final class RowResult {
        public final String identifier;
        public final String status;
        public final String errorMessage;
        public final String correlationId;
        public final String transactionId;
        public final String latitude;
        public final String longitude;
        public final String clientIpAddress;

        public RowResult(String identifier, String status, String errorMessage, String correlationId, 
                String transactionId, String latitude, String longitude, String clientIpAddress) {
            this.identifier = identifier;
            this.status = status;
            this.errorMessage = errorMessage;
            this.correlationId = correlationId;
            this.transactionId = transactionId;
            this.latitude = latitude;
            this.longitude = longitude;
            this.clientIpAddress = clientIpAddress;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("identifier", identifier);
            map.put("status", status);
            map.put("errorMessage", errorMessage);
            map.put("correlationId", correlationId);
            map.put("transactionId", transactionId);
            map.put("latitude", latitude);
            map.put("longitude", longitude);
            map.put("clientIpAddress", clientIpAddress);
            return map;
        }
    }

    public static final class BulkProcessResult<T> {
        public final int totalRecords;
        public final int successCount;
        public final int failureCount;
        public final List<RowResult> results;

        public BulkProcessResult(int totalRecords, int successCount, int failureCount, List<RowResult> results) {
            this.totalRecords = totalRecords;
            this.successCount = successCount;
            this.failureCount = failureCount;
            this.results = results;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("totalRecords", totalRecords);
            map.put("successCount", successCount);
            map.put("failureCount", failureCount);
            map.put("results", results.stream().map(RowResult::toMap).collect(Collectors.toList()));
            return map;
        }
    }
}
