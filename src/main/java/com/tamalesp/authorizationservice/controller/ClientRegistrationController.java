package com.tamalesp.authorizationservice.controller;

import com.tamalesp.authorizationservice.model.ClientRegistrationRequest;
import com.tamalesp.authorizationservice.model.ClientRegistrationResponse;
import com.tamalesp.authorizationservice.service.ClientRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientRegistrationController {

    private final ClientRegistrationService clientRegistrationService;

    public ClientRegistrationController(ClientRegistrationService clientRegistrationService) {
        this.clientRegistrationService = clientRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<ClientRegistrationResponse> registerClient(@Valid @RequestBody ClientRegistrationRequest request) {
        ClientRegistrationResponse response = clientRegistrationService.registerNewClient(request);
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }
}
