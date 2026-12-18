package com.integra.common.domain.model;

import lombok.ToString;

@ToString
public class Command extends Entity {

    public String clientId = "NA";
        
    public String clientRequestId = "NA";

    public String correlationId;

    public String transactionId;

    public String clientIpAddress = "0.0.0.0";

    public String latitude;

    public String longitude;

}
