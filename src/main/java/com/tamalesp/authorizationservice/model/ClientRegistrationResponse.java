package com.tamalesp.authorizationservice.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientRegistrationResponse {

    private String clientId;
    private String clientName;
    private String clientSecret;
}
