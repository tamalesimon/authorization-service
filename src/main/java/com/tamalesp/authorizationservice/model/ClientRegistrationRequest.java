package com.tamalesp.authorizationservice.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


import java.util.Set;

@Data
public class ClientRegistrationRequest {

    @NotBlank
    private String clientId;

    @NotBlank
    private String clientName;

    private Set<String> scopes;
}
