package com.tamalesp.authorizationservice.service;

import com.tamalesp.authorizationservice.model.ClientRegistrationRequest;
import com.tamalesp.authorizationservice.model.ClientRegistrationResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ClientRegistrationService {

    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientRegistrationService(RegisteredClientRepository registeredClientRepository, PasswordEncoder passwordEncoder) {
        this.registeredClientRepository = registeredClientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ClientRegistrationResponse registerNewClient(ClientRegistrationRequest request) {
        String clientSecret = UUID.randomUUID().toString();

        RegisteredClient newClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(request.getClientId())
                .clientSecret(passwordEncoder.encode(clientSecret))
                .clientName(request.getClientName())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scopes(scopes ->scopes.addAll(request.getScopes()))
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .build();

        registeredClientRepository.save(newClient);

        return ClientRegistrationResponse.builder()
                .clientId(newClient.getClientId())
                .clientName(newClient.getClientName())
                .clientSecret(newClient.getClientSecret())
                .build();

    }
}
