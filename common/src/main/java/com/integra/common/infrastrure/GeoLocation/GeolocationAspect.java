package com.integra.common.infrastrure.GeoLocation;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class GeolocationAspect extends AssertionConcern {

    @Autowired
    private GeoLocation geoLocation;

    @Before("execution(* com.integra.*.ports.adapter.services..*(..))")
    public void w_assignGeolocationHeaders(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length == 0) {
            return;
        } else {
            assignGeolocationHeaders(args[0]);
        }
    }

    private void assignGeolocationHeaders(Object requestBody) {
        HttpServletRequest request =
            ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        if (requestBody instanceof Command) {
            Command command = (Command) requestBody;
            geoLocation.assignGeoLocation(request, command);
        } else if (requestBody instanceof Query) {
            Query query = (Query) requestBody;
            geoLocation.assignGeoLocation(request, query);
        }
    }
}
