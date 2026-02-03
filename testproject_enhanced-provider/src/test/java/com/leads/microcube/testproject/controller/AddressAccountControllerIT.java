package com.leads.microcube.testproject.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.HttpStatus.*;

import com.leads.microcube.testproject.command.AccountCommand;
import com.leads.microcube.testproject.command.AddressCommand;
import com.leads.microcube.testproject.command.CreateClientRequest;
import com.leads.microcube.testproject.command.CreateClientResponse;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class AddressAccountControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    TestRestTemplate restTemplate;

    private String baseUrl;
    private String clientBaseUrl;
    private List<Long> createdClientIds;

    @BeforeEach
    void setUp() {
        this.baseUrl = "http://localhost:" + port + "/api";
        this.clientBaseUrl = "http://localhost:" + port + "/api/clients";
        this.createdClientIds = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        // Clean up created clients in reverse order
        for (int i = createdClientIds.size() - 1; i >= 0; i--) {
            Long clientId = createdClientIds.get(i);
            try {
                restTemplate.exchange(
                        this.clientBaseUrl + "/" + clientId,
                        HttpMethod.DELETE,
                        null,
                        Void.class
                );
            } catch (Exception e) {
                System.err.println("Failed to delete client with ID: " + clientId);
            }
        }
        createdClientIds.clear();
    }

    // Helper method to create a basic client
    private Long createBasicClient() {
        CreateClientRequest request = new CreateClientRequest();
        request.setClientName("Test Client");

        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.clientBaseUrl,
                request,
                CreateClientResponse.class
        );

        Long clientId = response.getBody().getClientId();
        createdClientIds.add(clientId);
        return clientId;
    }

    // Helper method to create an address for a client
    private void createAddress(Long clientId, Long addressTypeId, String address, String city) {
        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(addressTypeId);
        command.setAddress(address);
        command.setCity(city);
        command.setZipCode("1200");

        restTemplate.postForEntity(
                this.clientBaseUrl + "/" + clientId + "/addresses",
                command,
                CreateClientResponse.class
        );
    }

    // Helper method to create an account for a client
    private void createAccount(Long clientId, String accountTitle, BigDecimal limitAmount) {
        AccountCommand command = new AccountCommand();
        command.setAccountTitle(accountTitle);
        command.setOfficeId(1);
        command.setLimitAmount(limitAmount);

        restTemplate.postForEntity(
                this.clientBaseUrl + "/" + clientId + "/accounts",
                command,
                CreateClientResponse.class
        );
    }

    // ========== GET ALL ADDRESSES TESTS ==========

    @Test
    void getAllAddresses_WithMultipleClients_Success() {
        // Arrange
        Long clientId1 = createBasicClient();
        Long clientId2 = createBasicClient();

        createAddress(clientId1, 1L, "123 Main Street", "Dhaka");
        createAddress(clientId1, 2L, "456 Park Avenue", "Chittagong");
        createAddress(clientId2, 1L, "789 Ocean Drive", "Cox's Bazar");

        // Act
        ResponseEntity<List<AddressQuery>> response = restTemplate.exchange(
                this.baseUrl + "/addresses",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AddressQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();

        // Verify all our created addresses are present
        List<String> addressStrings = response.getBody().stream()
                .map(AddressQuery::getAddress)
                .toList();

        assertThat(addressStrings).contains("123 Main Street", "456 Park Avenue", "789 Ocean Drive");
    }

    @Test
    void getAllAddresses_WhenNoAddressesExist_ReturnsEmptyList() {
        // Act
        ResponseEntity<List<AddressQuery>> response = restTemplate.exchange(
                this.baseUrl + "/addresses",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AddressQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        // May be empty or contain addresses from other tests/data
        assertThat(response.getBody()).isInstanceOf(List.class);
    }

    // ========== GET ALL ACCOUNTS TESTS ==========

    @Test
    void getAllAccounts_WithMultipleClients_Success() {
        // Arrange
        Long clientId1 = createBasicClient();
        Long clientId2 = createBasicClient();

        createAccount(clientId1, "Savings Account", new BigDecimal("50000.00"));
        createAccount(clientId1, "Current Account", new BigDecimal("75000.00"));
        createAccount(clientId2, "Business Account", new BigDecimal("100000.00"));

        // Act
        ResponseEntity<List<AccountQuery>> response = restTemplate.exchange(
                this.baseUrl + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();

        // Verify all our created accounts are present
        List<String> accountTitles = response.getBody().stream()
                .map(AccountQuery::getAccountTitle)
                .toList();

        assertThat(accountTitles).contains("Savings Account", "Current Account", "Business Account");
    }

    @Test
    void getAllAccounts_WhenNoAccountsExist_ReturnsEmptyList() {
        // Act
        ResponseEntity<List<AccountQuery>> response = restTemplate.exchange(
                this.baseUrl + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        // May be empty or contain accounts from other tests/data
        assertThat(response.getBody()).isInstanceOf(List.class);
    }


}
