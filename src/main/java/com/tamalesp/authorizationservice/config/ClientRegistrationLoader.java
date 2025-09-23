package com.tamalesp.authorizationservice.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import java.util.UUID;

@Configuration
public class ClientRegistrationLoader {

    @Bean
    public CommandLineRunner dataLoader(RegisteredClientRepository registeredClientRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            RegisteredClient existingClient = registeredClientRepository.findByClientId("onboarding-service-client");
            if(existingClient == null) {
                RegisteredClient onboardingServiceClient = RegisteredClient.withId(UUID.randomUUID().toString())
                        .clientId("onboarding-service-client")
                        .clientSecret(passwordEncoder.encode("HIG287q39hZE7jaX8LzBYr57397iIdM5"))
                        .clientName("onboarding-service-client")
                        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                        .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                        .redirectUri("http://localhost:8080/oauth/authorize")
                        .scope("onboarding:write")
                        .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                        .tokenSettings(null)
                        .postLogoutRedirectUris(uris -> uris.add("http://localhost:8080/logout"))
                        .build();
                registeredClientRepository.save(onboardingServiceClient);
                System.out.println("Registered new client 'onboarding-service-client'.");

            }else{
                System.out.println("Client 'onboarding-service-client' already exists. Skipping registration.");
            }

            // onboard the admin client
            RegisteredClient adminClient = registeredClientRepository.findByClientId("admin-client");
            if(adminClient == null) {
                 adminClient = RegisteredClient.withId(UUID.randomUUID().toString())
                        .clientId("admin-client")
                         .clientName("admin")
                        .clientSecret(passwordEncoder.encode("4pbw79QZIPxUfWG51He3Qwf84grGO2pd"))
                        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                        .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                        .scope("admin:write") // <-- This is where the scope is assigned
                         .redirectUri("http://localhost:8080/oauth/authorize")
                        .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                         .postLogoutRedirectUris(uris -> uris.add("http://localhost:8080/logout"))
                        .build();
                registeredClientRepository.save(adminClient);
            }
        };
    }
}
