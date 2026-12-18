package com.integra.common.infrastrure;

import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * UserProperties
 */
public class UserProperties {

	public static String resolvePlaceholders(String value, Properties properties) {
		// Replace ${placeholder} with actual value from properties
		while (value.contains("${")) {
			int startIndex = value.indexOf("${");
			int endIndex = value.indexOf("}", startIndex);
			if (startIndex != -1 && endIndex != -1) {
				String placeholder = value.substring(startIndex + 2, endIndex);
				String replacement = properties.getProperty(placeholder);
				if (replacement != null) {
					value = value.substring(0, startIndex) + replacement + value.substring(endIndex + 1);
				} else {
					throw new IllegalArgumentException("No replacement found for placeholder: " + placeholder);
				}
			} else {
				throw new IllegalArgumentException("Unclosed placeholder in value: " + value);
			}
		}
		return value;
	}

	public static Map<String, String> readProperties(Properties properties) {
		Map<String, String> prop = properties.entrySet().stream()
				.collect(Collectors.toMap(e -> e.getKey().toString().toLowerCase(), // Convert keys to lowercase
						e -> UserProperties.resolvePlaceholders(e.getValue().toString(), properties)));
		return prop;
	}
}
