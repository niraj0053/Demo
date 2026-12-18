package com.integra.common.service.mcp;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.*;

@Component
public class SpringEndpointLoader {

    private final RequestMappingHandlerMapping mapping;
    private final ToolRegistry registry;

    // ✅ Only allow these HTTP methods
    private static final Set<String> ALLOWED_METHODS = Set.of("POST", "PUT", "DELETE");

    public SpringEndpointLoader(
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mapping,
            ToolRegistry registry) {

        this.mapping = mapping;
        this.registry = registry;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadEndpoints() {

        mapping.getHandlerMethods().forEach((info, handler) -> {

            Set<String> patterns = new HashSet<>();

            // ✅ Extract paths safely
            if (info.getPathPatternsCondition() != null) {
                info.getPathPatternsCondition().getPatterns()
                        .forEach(p -> patterns.add(p.getPatternString()));
            }

            if (info.getPatternsCondition() != null) {
                patterns.addAll(info.getPatternsCondition().getPatterns());
            }

            if (patterns.isEmpty()) {
                return;
            }

            // ✅ Handle missing HTTP methods (default case)
            Set<RequestMethod> methods = info.getMethodsCondition().getMethods();

            if (methods.isEmpty()) {
                methods = Set.of(RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE);
            }

            for (RequestMethod httpMethod : methods) {

                if (!ALLOWED_METHODS.contains(httpMethod.name())) {
                    continue;
                }

                for (String url : patterns) {

                    String toolName = generateToolName(httpMethod.name(), url);
                    String description = generateDescription(handler, httpMethod.name(), url);

                    Map<String, Object> properties = new HashMap<>();

                    Parameter[] params = handler.getMethod().getParameters();

                    for (Parameter param : params) {

                        if (param.isAnnotationPresent(RequestBody.class)) {

                            Class<?> dto = param.getType();

                            for (Field field : dto.getDeclaredFields()) {

                                field.setAccessible(true);

                                Schema schema = field.getAnnotation(Schema.class);

                                String fieldDescription = "";
                                String example = "";

                                if (schema != null) {
                                    fieldDescription = schema.description();
                                    example = schema.example();
                                }

                                Map<String, Object> property = new HashMap<>();
                                property.put("type", mapType(field.getType()));
                                property.put("description", fieldDescription);

                                if (!example.isEmpty()) {
                                    property.put("example", example);
                                }

                                properties.put(field.getName(), property);
                            }

                        } else {
                            Map<String, Object> property = new HashMap<>();
                            property.put("type", mapType(param.getType()));
                            property.put("description", param.getName());

                            properties.put(param.getName(), property);
                        }
                    }

                    Map<String, Object> inputSchema = Map.of(
                            "type", "object",
                            "properties", properties
                    );

                    // ✅ Updated constructor with description
                    McpTool tool = new McpTool(toolName,description,httpMethod.name(),url,inputSchema,handler);
                    registry.register(tool);
                }
            }
        });
    }

    // ✅ Tool Name Generator
    private String generateToolName(String method, String path) {

        String[] parts = path.split("/");
        List<String> meaningfulParts = new ArrayList<>();

        for (String part : parts) {
            if (part == null || part.isBlank())
                continue;
            if (part.startsWith("{") && part.endsWith("}"))
                continue;

            meaningfulParts.add(part.toLowerCase());
        }

        int size = meaningfulParts.size();

        String resource = size > 0 ? meaningfulParts.get(size - 1) : "root";
        String parent = size > 1 ? meaningfulParts.get(size - 2) : "";

        String name = parent.isEmpty()
                ? method.toLowerCase() + "_" + resource
                : method.toLowerCase() + "_" + parent + "_" + resource;

        return name.length() > 64 ? name.substring(0, 64) : name;
    }

    // ✅ Description Generator (Swagger + fallback)
    private String generateDescription(Object handler, String httpMethod, String path) {

        // 🔥 Try Swagger first
        Operation operation = ((org.springframework.web.method.HandlerMethod) handler)
                .getMethodAnnotation(Operation.class);

        if (operation != null && !operation.summary().isEmpty()) {
            return operation.summary();
        }

        // 🔥 Fallback logic
        String action;

        switch (httpMethod) {
            case "POST":
                action = "Create";
                break;
            case "PUT":
                action = "Update";
                break;
            case "DELETE":
                action = "Delete";
                break;
            default:
                action = "Operate on";
        }

        String[] parts = path.split("/");
        List<String> meaningfulParts = new ArrayList<>();

        for (String part : parts) {
            if (part == null || part.isBlank())
                continue;
            if (part.startsWith("{") && part.endsWith("}"))
                continue;

            meaningfulParts.add(part.toLowerCase());
        }

        String resource = meaningfulParts.isEmpty()
                ? "resource"
                : meaningfulParts.get(meaningfulParts.size() - 1);

        return action + " " + resource;
    }

    // ✅ Type Mapping
    private String mapType(Class<?> type) {

        if (type == Integer.class || type == int.class)
            return "number";
        if (type == Long.class || type == long.class)
            return "number";
        if (type == Double.class || type == double.class)
            return "number";
        if (type == Float.class || type == float.class)
            return "number";
        if (type == Boolean.class || type == boolean.class)
            return "boolean";
        if (type.isEnum())
            return "string";

        return "string";
    }
}