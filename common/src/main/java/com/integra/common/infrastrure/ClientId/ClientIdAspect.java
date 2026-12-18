package com.integra.common.infrastrure.ClientId;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;

import jakarta.servlet.http.HttpServletRequest;

@Component
@Aspect
public class ClientIdAspect extends AssertionConcern {

    @Autowired
    private ClientId clientId;

   
    @Before("execution(* com.integra.*.ports.adapter.services..*(..))")
    public void assignClientIdHeaders(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length == 0) {
            return;
        } else {
            assignClientIdHeaders(args[0]);
        }
    }

    private void assignClientIdHeaders(Object requestBody) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();

        if (requestBody instanceof Command) {
            Command command = (Command) requestBody;
            clientId.assignClientId(request, command);
        } else if (requestBody instanceof Query) {
            Query query = (Query) requestBody;
            clientId.assignClientId(request, query);
        }
    }
}
