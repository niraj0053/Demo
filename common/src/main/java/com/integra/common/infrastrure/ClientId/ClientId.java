package com.integra.common.infrastrure.ClientId;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class ClientId {

    private String clientId(HttpServletRequest request) {
        String clientId = request.getHeader("X-Client-Id");
        if (clientId == null || clientId.isBlank()) {
            clientId = "N/A";
        }
        return clientId;
    }

    public void assignClientId(HttpServletRequest request, Command command) {
        command.clientId = clientId(request);
    }

    public void assignClientId(HttpServletRequest request, Query query) {
        query.clientId = clientId(request);
    }
}
