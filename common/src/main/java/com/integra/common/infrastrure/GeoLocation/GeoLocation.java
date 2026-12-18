package com.integra.common.infrastrure.GeoLocation;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class GeoLocation {

    private String latitude(HttpServletRequest request) {
        String latitude = request.getHeader("X-Geolocation-Latitude");
        if (latitude == null || latitude.isBlank()) {
            latitude = "90.00";
        }
        return latitude;
    }

    private String longitude(HttpServletRequest request) {
        String longitude = request.getHeader("X-Geolocation-Longitude");
        if (longitude == null || longitude.isBlank()) {
            longitude = "45.00";
        }
        return longitude;
    }

    private String clientIpAddress(HttpServletRequest request) {
        String clientIpAddress = request.getHeader("X-Original-Forwarded-For");
        if (clientIpAddress == null || clientIpAddress.isBlank()) {
            clientIpAddress = "0.0.0.0";
        }
        return clientIpAddress;
    }


    public void assignGeoLocation(HttpServletRequest request, Command command) {
        command.clientIpAddress = clientIpAddress(request);
        command.latitude = latitude(request);
        command.longitude = longitude(request);
    }

    public void assignGeoLocation(HttpServletRequest request, Query query) {
        query.clientIpAddress = clientIpAddress(request);
        query.latitude = latitude(request);
        query.longitude = longitude(request);
    }
}
