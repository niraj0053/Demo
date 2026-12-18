package com.integra.common.infrastrure.requestValidator;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.Command;
import com.integra.common.infrastrure.UserProperties;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.stereotype.Component;

@Aspect
@Component
@ConditionalOnProperty(
    prefix = "lexical",
    name = "validation.enabled",
    havingValue = "true",
    matchIfMissing = false
)
@PropertySource(
    {
        "classpath:context.lexical.properties",
        "classpath:common.lexical.properties",
    }
)
public class PayloadFieldValidator extends AssertionConcern {

    private final Pattern globalPatternCompiled;
    private final Map<String, String> lexicalPatterns;

    public PayloadFieldValidator(
        @Value("${aplhanumeric.lexical}") String globalPattern
    ) throws Exception {
        if (globalPattern == null) {
            throw new IllegalArgumentException("Global pattern cannot be null");
        }
        this.globalPatternCompiled = Pattern.compile(globalPattern);

        // Load properties from lexical.properties
        Properties contextLexical = PropertiesLoaderUtils.loadAllProperties(
            "context.lexical.properties"
        );
        Properties commonLexical = PropertiesLoaderUtils.loadAllProperties(
            "common.lexical.properties"
        );

        // Combine properties
        Properties lexical = new Properties();
        lexical.putAll(contextLexical);
        lexical.putAll(commonLexical);

        this.lexicalPatterns = lexical
            .entrySet()
            .stream()
            .collect(
                Collectors.toMap(
                    e -> e.getKey().toString().toLowerCase(), // Convert keys to lowercase
                    e ->
                        UserProperties.resolvePlaceholders(
                            e.getValue().toString(),
                            lexical
                        )
                )
            );
    }

    @Around("execution(* com.integra.*.application..*(..)) && args(command,..)")
    public Object validateFields(ProceedingJoinPoint joinPoint, Object command)
        throws Throwable {

        if (command != null && command instanceof Command) {
            String commandName = command
                .getClass()
                .getSimpleName()
                .toLowerCase(); // Convert command name to lowercase
            try {
               
                validateCommandFields(command, commandName);
            } catch (IllegalArgumentException e) {
                System.err.println(
                    "Payload validation failed for command " +
                    commandName +
                    ": " +
                    e.getMessage()
                );
                throw e;
            }
        }

        return joinPoint.proceed();
    }

    private void validateCommandFields(Object command, String commandName)
        throws IllegalAccessException {
        Field[] fields = command.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            String fieldName = field.getName().toLowerCase(); // Convert field name to lowercase
            Object value = field.get(command);

            if (value != null && value instanceof String) {
                validateField((String) value, fieldName, commandName);
            } else if (value != null && value instanceof Map) {
                validateMapField((Map<?, ?>) value, fieldName, commandName);
            }
        }
    }

    private void validateMapField(
        Map<?, ?> map,
        String fieldName,
        String commandName
    ) {
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            Object value = entry.getValue();

            if (key instanceof String && value instanceof String) {
                String fullFieldName =
                    fieldName + "." + ((String) key).toLowerCase(); // Combine field name and key

                validateField((String) value, fullFieldName, commandName);
            }
        }
    }

    private void validateField(
        String value,
        String fieldName,
        String commandName
    ) {
        assertArgumentNotNull(value, "Value is null for field: " + fieldName);

        String patternKey = commandName + "." + fieldName;
        String patternString = lexicalPatterns.get(patternKey);

       

        if (patternString != null) {
            Pattern fieldPattern = Pattern.compile(patternString);
            assertValidText(
                value,
                fieldName,
                commandName,
                "Invalid characters found in field value: " + value,
                fieldPattern
            );
        } else {
            assertValidText(
                value,
                fieldName,
                commandName,
                "Invalid characters found in field value: " + value,
                globalPatternCompiled
            );
        }
    }

    private void assertValidText(
        String value,
        String fieldName,
        String commandName,
        String message,
        Pattern pattern
    ) {
        if (value.isBlank() == false && !pattern.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Command: " +
                commandName +
                ", Field: " +
                fieldName +
                " - " +
                message
            );
        }
    }
}
