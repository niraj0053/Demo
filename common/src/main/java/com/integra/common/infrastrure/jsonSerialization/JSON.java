package com.integra.common.infrastrure.jsonSerialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.integra.common.AssertionConcern;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class JSON extends AssertionConcern {

    public static Map<String, String> convertJsonStringToJsonObject(
        String jsonString
    ) {
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> flattenedMap = new HashMap<>();

        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            flatten(rootNode, "", flattenedMap);
        } catch (JsonMappingException e) {
            throw new IllegalArgumentException(
                "Invalid JSON string. Unable to convert it to a JSON object."
            );
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                "Invalid JSON string. Unable to convert it to a JSON object."
            );
        } finally {}

        return flattenedMap;
    }

    private static void flatten(
        JsonNode node,
        String prefix,
        Map<String, String> flattenedMap
    ) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                flatten(
                    field.getValue(),
                    prefix + field.getKey() + ".",
                    flattenedMap
                );
            }
        } else if (node.isArray()) {
            int index = 0;
            for (JsonNode item : node) {
                flatten(item, prefix + index + ".", flattenedMap);
                index++;
            }
        } else {
            flattenedMap.put(
                prefix.substring(0, prefix.length() - 1),
                node.asText()
            );
        }
    }

    public static Map<String, String> renameFields(
        Map<String, String> flattenedMap,
        Map<String, String> renameMapping,
        String prefix
    ) {
        Map<String, String> renamedMap = new HashMap<>();
        for (Map.Entry<String, String> entry : flattenedMap.entrySet()) {
            String key = prefix + "." + entry.getKey();
            key = key.toLowerCase();

            String newKey = renameMapping.getOrDefault(key, entry.getKey());

            renamedMap.put(newKey, entry.getValue());
        }
        return renamedMap;
    }
}
