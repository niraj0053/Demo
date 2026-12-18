package com.integra.customermgmt.infrastructure.services;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.config.infrastructure.service.CSOContext;
import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import com.integra.customermgmt.domain.model.KYC.Person.Device.id.DeviceId;
import com.integra.customermgmt.domain.model.KYC.Person.Device.service.ThirdPartyDeviceMapper;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;


//@Service("#{T(com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.ThirdPartyDeviceMapperType.Provider).CSO.toString()}")
@Service("CSO")
public class CSOThirdPartyDeviceMapper extends AssertionConcern implements ThirdPartyDeviceMapper {

    private final WebClient.Builder webClientBuilder;
    private final CSOContext csoContext;

    public CSOThirdPartyDeviceMapper(
            WebClient.Builder webClientBuilder,
            CSOContext csoContext) {
        this.webClientBuilder = webClientBuilder;
        this.csoContext = csoContext;
    }

    @Override
    @SuppressWarnings("null")
    public DeviceId map(Device device) {
        CSOUserRegMapRequest request = CSOUserRegMapRequest.from(device);

        String url = csoContext.getHost() + csoContext.getUserRegisterEndpoint();

        @SuppressWarnings("unchecked")
        Map<String, Object> response = webClientBuilder.build()
                .post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .block(Duration.ofSeconds(10));

        this.assertArgumentNotNull(
                response,
                DefinedErrorCodes.ErrorCodes.DEVICE_REQUIRED.toString()
        );

        String bindingId = (String) response.get("bindingId");
        this.assertArgumentNotNull(
                bindingId,
                DefinedErrorCodes.ErrorCodes.DEVICE_REQUIRED.toString()
        );
        return new DeviceId(bindingId);
    }
}

