package com.integra.common.service.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

@Service
public class McpService {

    private final ToolRegistry registry;
    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;

    public McpService(
            ToolRegistry registry,
            ApplicationContext applicationContext,
            ObjectMapper objectMapper) {

        this.registry = registry;
        this.applicationContext = applicationContext;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> handle(Map<String, Object> request, Map<String, String> headers) {

        Object id = request.getOrDefault("id", "1");

        try {
            String method = (String) request.get("method");

            if ("initialize".equals(method)) {
                return initialize(id);
            }

            if ("tools/list".equals(method)) {
                return listTools(id);
            }

            if ("tools/call".equals(method)) {
                return callTool(id, request);
            }

            return error(id, -32601, "Unknown method");

        } catch (Exception e) {
            return error(id, 500, "Internal MCP error");
        }
    }

    private Map<String, Object> initialize(Object id) {
        return Map.of(
                "jsonrpc", "2.0",
                "id", id,
                "result", Map.of(
                        "protocolVersion", "2024-11-05",
                        "capabilities", Map.of(
                                "tools", Map.of("listChanged", false)),
                        "serverInfo", Map.of(
                                "name", "spring-mcp-server",
                                "version", "1.0")));
    }

    private Map<String, Object> listTools(Object id) {
        return Map.of(
                "jsonrpc", "2.0",
                "id", id,
                "result", Map.of(
                        "tools", registry.getTools()));
    }

    private Map<String, Object> callTool(Object id, Map<String, Object> request) {

        Map<String, Object> params = castToMap(request.get("params"));

        if (params == null || params.get("name") == null) {
            return error(id, -32602, "Tool name is required");
        }

        String toolName = (String) params.get("name");

        McpTool tool = registry.get(toolName);

        if (tool == null) {
            return error(id, -32601, "Tool not found: " + toolName);
        }

        Map<String, Object> arguments = castToMap(params.get("arguments"));

        if (arguments == null) {
            return error(id, -32602, "Arguments are required");
        }

        try {
            Object controller = applicationContext.getBean(
                    tool.getHandlerMethod().getBeanType());

            Method method = tool.getHandlerMethod().getMethod();

            Object dto = objectMapper.convertValue(
                    arguments,
                    method.getParameterTypes()[0]);

            Object result = method.invoke(controller, dto);

            return success(id, result);

        } catch (Exception ex) {
            Throwable actual = (ex instanceof InvocationTargetException)
                    ? ((InvocationTargetException) ex).getTargetException()
                    : ex;

            return handleToolError(id, actual);
        }
    }

    private Map<String, Object> handleToolError(Object id, Throwable ex) {

        if (ex instanceof HttpStatusCodeException) {

            HttpStatusCodeException httpEx = (HttpStatusCodeException) ex;

            String body = httpEx.getResponseBodyAsString();
            int status = httpEx.getStatusCode().value();

            return error(id, status, extractMessage(body));
        }

        if (ex instanceof IllegalArgumentException) {
            return error(id, 400, ex.getMessage());
        }

        return error(id, 500, safeMessage(ex));
    }

    private String extractMessage(String body) {

        if (body == null || body.isBlank()) {
            return "Unknown API error";
        }

        body = body.trim();

        if (!body.startsWith("{") && !body.startsWith("[")) {
            return body;
        }

        try {
            Map<String, Object> map = objectMapper.readValue(body, Map.class);

            Object msg = map.get("errorMessage");
            if (msg == null)
                msg = map.get("message");
            if (msg == null)
                msg = map.get("debugMessage");

            return msg != null ? String.valueOf(msg) : body;

        } catch (Exception e) {
            return body; 
        }
    }

    private String safeMessage(Throwable ex) {

        if (ex == null)
            return "Unknown error";

        String msg = ex.getMessage();

        if (msg != null && msg.contains("Unrecognized token")) {
            return "Invalid response from downstream service";
        }

        return msg != null ? msg : "Internal server error";
    }

    private Map<String, Object> success(Object id, Object result) {
        return Map.of(
                "jsonrpc", "2.0",
                "id", id,
                "result", Map.of(
                        "content", List.of(
                                Map.of(
                                        "type", "text",
                                        "text", String.valueOf(result)))));
    }

    private Map<String, Object> error(Object id, int code, String message) {
        return Map.of(
                "jsonrpc", "2.0",
                "id", id,
                "error", Map.of(
                        "code", code,
                        "message", message,
                        "type", "tool_error"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castToMap(Object obj) {
        if (!(obj instanceof Map)) {
            throw new IllegalArgumentException("Invalid request format");
        }
        return (Map<String, Object>) obj;
    }
}
