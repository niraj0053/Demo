package com.integra.common.service.mcp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

public class JwtMcpUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @SuppressWarnings("unchecked")
    public static Set<String> extractMcpRoles(String token) {

        try {
            String[] parts = token.split("\\.");
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));

            Map<String, Object> payload = objectMapper.readValue(
                    payloadJson,
                    new TypeReference<Map<String, Object>>() {}
            );

            Set<String> result = new HashSet<>();

            // 🔥 CORRECT PATH
            Map<String, Object> resourceAccess =
                    (Map<String, Object>) payload.get("resource_access");

            if (resourceAccess == null) return result;

            Map<String, Object> clientAccess =
                    (Map<String, Object>) resourceAccess.get("ewallet-cli-client");

            if (clientAccess == null) return result;

            List<String> roles = (List<String>) clientAccess.get("roles");

            if (roles == null) return result;

            for (String role : roles) {
                if (role.startsWith("mcp.")) {
                    result.add(role);
                }
            }

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptySet();
        }
    }

    public static Set<String> extractAllowedTools(String token) {

        Set<String> mcpRoles = extractMcpRoles(token);

        Set<String> tools = new HashSet<>();

        for (String role : mcpRoles) {
            tools.add(role.replace("mcp.", ""));
        }

        return tools;
    }
}
