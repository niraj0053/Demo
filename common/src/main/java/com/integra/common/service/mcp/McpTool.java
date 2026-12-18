package com.integra.common.service.mcp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.web.method.HandlerMethod;

import java.util.Map;

public class McpTool {

    private final String name;
    private final String description;
    private final String method;
    private final String path;
    private final Map<String, Object> inputSchema;

    @JsonIgnore
    private final HandlerMethod handlerMethod;

    public McpTool(
            String name,
            String description,
            String method,
            String path,
            Map<String, Object> inputSchema,
            HandlerMethod handlerMethod
    ) {
        this.name = name;
        this.description = description;
        this.method = method;
        this.path = path;
        this.inputSchema = inputSchema;
        this.handlerMethod = handlerMethod;
    }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public String getMethod() { return method; }

    public String getPath() { return path; }

    public Map<String, Object> getInputSchema() { return inputSchema; }

    @JsonIgnore
    public HandlerMethod getHandlerMethod() { return handlerMethod; }

    @Override
    public String toString() {
        return "McpTool{" +
                "name='" + name + '\'' +
                ", method='" + method + '\'' +
                ", path='" + path + '\'' +
                '}';
    }
}