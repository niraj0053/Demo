package com.integra.common.ports.adapter.mcp;

import com.integra.common.service.mcp.McpService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/mcp")
public class McpApplicationService {

    private final McpService mcpService;

    public McpApplicationService(McpService mcpService) {
        this.mcpService = mcpService;
    }

    @RequestMapping(value = "/", method = {RequestMethod.POST})
    public Map<String, Object> handle(@RequestBody Map<String, Object> request, @RequestHeader Map<String, String> headers) {
        return mcpService.handle(request, headers);
    }
}
