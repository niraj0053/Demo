package com.integra.common.infrastrure;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

@Component
public class YamlProperties {

    public static Map<String, String> read(String filePath) throws IOException {
        Map<String, String> properties = new HashMap<String, String>();
        ClassLoader classLoader = YamlProperties.class.getClassLoader();

        Yaml yaml = new Yaml();
        try (
            InputStream inputStream = classLoader.getResourceAsStream(filePath)
        ) {
            if (inputStream == null) {
                throw new IllegalArgumentException(
                    String.format(
                        "%s File not found in resource path",
                        filePath
                    )
                );
            }
            Map<String, Object> yamlMap = yaml.load(inputStream);
            properties = flattenNestedMap("", yamlMap);
        }

        return properties;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> flattenNestedMap(
        String prefix,
        Map<String, Object> map
    ) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key =
                (prefix.isEmpty() ? "" : prefix + ".") + entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                // Recursively flatten nested map
                result.putAll(
                    flattenNestedMap(key, (Map<String, Object>) value)
                );
            } else {
                // Directly put the value if it's not a map
                result.put(key, value.toString());
            }
        }
        return result;
    }
}
