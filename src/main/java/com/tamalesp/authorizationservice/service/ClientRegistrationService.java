package com.tamalesp.authorizationservice.service;

import com.tamalesp.authorizationservice.model.ClientRegistrationRequest;
import com.tamalesp.authorizationservice.model.ClientRegistrationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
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
                .clientSecret(clientSecret)
                .build();

    }

    public ClientRegistrationResponse resetClientSecret(String clientId) {
        RegisteredClient existingClient = registeredClientRepository.findByClientId(clientId);
        if (existingClient == null) {
            throw new IllegalStateException("Client with id " + clientId + " does not exists");
        }

        String newClientSecret = UUID.randomUUID().toString();

        RegisteredClient updatedClient = RegisteredClient.from(existingClient)
                .clientSecret(passwordEncoder.encode(newClientSecret))
                .build();

        log.info("Client with id {} has been reset", clientId);
        log.info("updated client "+updatedClient);

        registeredClientRepository.save(updatedClient);

        return ClientRegistrationResponse.builder()
                .clientName(updatedClient.getClientName())
                .clientId(updatedClient.getClientId())
                .clientSecret(newClientSecret)
                .build();
    }
}
