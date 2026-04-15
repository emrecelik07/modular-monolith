package com.emrecelik07_burakh.banking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.emrecelik07_burakh.banking.config.TestSecurityConfig;
import com.jayway.jsonpath.JsonPath;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * System integration test for the banking-service.
 *
 * Uses:
 *  - H2 in-memory database  (real DB stays clean)
 *  - Mock JwtDecoder          (Keycloak stays clean)
 *  - MockMvc                  (full HTTP round-trip through all layers)
 *
 * The tests run in order and share state via instance fields,
 * simulating a real user flow:
 *   Create Customer → Create 2 Accounts → Deposit → Withdraw → Transfer
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BankingSystemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String KEYCLOAK_USER_ID = "system-test-user-id";

    // Shared state across ordered tests
    private UUID customerPublicId;
    private UUID accountPublicId;
    private String accountIban;
    private UUID secondAccountPublicId;
    private String secondAccountIban;

    // ── Tests ───────────────────────────────────────────────────────────

    @Test
    @Order(1)
    void createCustomer_ReturnsCreated() throws Exception {
        String body = """
                {"fullName":"System Test User","email":"systemtest@example.com","phoneNumber":"5551234567"}
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/customers/internal/{keycloakUserId}", KEYCLOAK_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("System Test User"))
                .andExpect(jsonPath("$.publicId").exists())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        customerPublicId = UUID.fromString(JsonPath.read(json, "$.publicId"));
    }

    @Test
    @Order(2)
    void createBankAccount_ReturnsCreated() throws Exception {
        String body = String.format("""
                {"customerPublicId":"%s","currency":"TRY","bankAccountType":"CHECKING"}
                """, customerPublicId);

        MvcResult result = mockMvc.perform(post("/api/v1/accounts")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currency").value("TRY"))
                .andExpect(jsonPath("$.balance").value(0))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        accountPublicId = UUID.fromString(JsonPath.read(json, "$.publicId"));
        accountIban = JsonPath.read(json, "$.iban");
    }

    @Test
    @Order(3)
    void createSecondBankAccount_ForTransferTest() throws Exception {
        String body = String.format("""
                {"customerPublicId":"%s","currency":"TRY","bankAccountType":"DEPOSIT"}
                """, customerPublicId);

        MvcResult result = mockMvc.perform(post("/api/v1/accounts")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        secondAccountPublicId = UUID.fromString(JsonPath.read(json, "$.publicId"));
        secondAccountIban = JsonPath.read(json, "$.iban");
    }

    @Test
    @Order(4)
    void deposit_IncreasesBalance() throws Exception {
        mockMvc.perform(post("/api/v1/accounts/{publicId}/deposit", accountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":500.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500.00));
    }

    @Test
    @Order(5)
    void withdraw_DecreasesBalance() throws Exception {
        mockMvc.perform(post("/api/v1/accounts/{publicId}/withdraw", accountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(400.00));
    }

    @Test
    @Order(6)
    void withdraw_InsufficientFunds_ReturnsError() throws Exception {
        mockMvc.perform(post("/api/v1/accounts/{publicId}/withdraw", accountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":9999.00}
                                """))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @Order(7)
    void transfer_MovesMoneyBetweenAccounts() throws Exception {
        // Deposit into second account so it has a starting balance
        mockMvc.perform(post("/api/v1/accounts/{publicId}/deposit", secondAccountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":50.00}
                                """))
                .andExpect(status().isOk());

        // Transfer 200 from first (400) to second (50)
        String transferBody = String.format("""
                {"sourceIban":"%s","targetIban":"%s","amount":200.00,"description":"System test transfer"}
                """, accountIban, secondAccountIban);

        mockMvc.perform(post("/api/v1/transactions/transfer")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionStatus").value("SUCCESS"))
                .andExpect(jsonPath("$.amount").value(200.00));

        // Verify source balance: 400 - 200 = 200
        mockMvc.perform(get("/api/v1/accounts/{publicId}", accountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(200.00));

        // Verify target balance: 50 + 200 = 250
        mockMvc.perform(get("/api/v1/accounts/{publicId}", secondAccountPublicId)
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_USER_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(250.00));
    }
}
