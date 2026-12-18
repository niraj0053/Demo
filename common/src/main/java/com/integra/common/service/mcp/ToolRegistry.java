package com.integra.common.service.mcp;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class ToolRegistry {

    private final Map<String, McpTool> tools = new HashMap<>();

    public void register(McpTool tool) {
        tools.put(tool.getName(), tool);
    }

    public McpTool get(String name) {
        return tools.get(name);
    }

    public Collection<McpTool> getTools() {
        return tools.values();
    }
}
