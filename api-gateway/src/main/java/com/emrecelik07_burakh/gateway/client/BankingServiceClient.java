package com.emrecelik07_burakh.gateway.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class BankingServiceClient {

    private final RestClient restClient;

    public BankingServiceClient(@Value("${spring.cloud.gateway.server.webmvc.routes[0].uri:http://localhost:8081}") String bankingUri) {
        this.restClient = RestClient.builder()
                .baseUrl(bankingUri)
                .build();
    }

    record InternalCreateCustomerRequest(String fullName, String email, String phoneNumber) {}

    public void createCustomer(String keycloakUserId, String fullName, String email, String phoneNumber) {
        log.info("Calling banking service to create customer for Keycloak ID: {}", keycloakUserId);
        
        InternalCreateCustomerRequest request = new InternalCreateCustomerRequest(fullName, email, phoneNumber);
        
        restClient.post()
                .uri("/api/v1/customers/internal/{keycloakUserId}", keycloakUserId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
                
        log.info("Successfully created banking customer profile");
    }

    public void deactivateCustomer(String keycloakUserId) {
        log.info("Calling banking service to deactivate customer for Keycloak ID: {}", keycloakUserId);
        
        restClient.delete()
                .uri("/api/v1/customers/internal/{keycloakUserId}", keycloakUserId)
                .retrieve()
                .toBodilessEntity();
                
        log.info("Successfully deactivated banking customer profile");
    }
}
