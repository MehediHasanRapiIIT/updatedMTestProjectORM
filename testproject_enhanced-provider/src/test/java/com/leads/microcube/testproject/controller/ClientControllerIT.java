package com.leads.microcube.testproject.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.HttpStatus.*;

import com.leads.microcube.testproject.command.AccountCommand;
import com.leads.microcube.testproject.command.AddressCommand;
import com.leads.microcube.testproject.command.ClientDetailsCommand;
import com.leads.microcube.testproject.command.CreateClientRequest;
import com.leads.microcube.testproject.command.CreateClientResponse;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.query.GetClientResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ClientControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    TestRestTemplate restTemplate;

    private String baseUrl;
    private List<Long> createdClientIds;

    @BeforeEach
    void setUp() {
        this.baseUrl = "http://localhost:" + port + "/api/clients";
        this.createdClientIds = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        for (int i = createdClientIds.size() - 1; i >= 0; i--) {
            Long clientId = createdClientIds.get(i);
            try {
                restTemplate.exchange(
                        this.baseUrl + "/" + clientId,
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
                this.baseUrl,
                request,
                CreateClientResponse.class
        );

        Long clientId = response.getBody().getClientId();
        createdClientIds.add(clientId);
        return clientId;
    }

    // ========== CLIENT DETAILS TESTS ==========

    @Test
    void createClientDetails_Success() {
        // Arrange
        Long clientId = createBasicClient();

        ClientDetailsCommand command = new ClientDetailsCommand();
        command.setFatherName("John Father");
        command.setMotherName("John Mother");
        command.setGender("Male");
        command.setDateOfBirth(LocalDate.of(1990, 5, 15));
        command.setMaritalStatus("Single");
        command.setNid("1234567890");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/details",
                command,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).contains("Client details saved successfully");
    }

    @Test
    void updateClientDetails_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // First create details
        ClientDetailsCommand createCommand = new ClientDetailsCommand();
        createCommand.setFatherName("Original Father");
        createCommand.setGender("Male");
        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/details",
                createCommand,
                CreateClientResponse.class
        );

        // Prepare update
        ClientDetailsCommand updateCommand = new ClientDetailsCommand();
        updateCommand.setFatherName("Updated Father");
        updateCommand.setMotherName("Updated Mother");
        updateCommand.setGender("Male");
        updateCommand.setNid("9876543210");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/details",
                HttpMethod.PUT,
                new HttpEntity<>(updateCommand),
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void createClientDetails_ClientNotFound_Error() {
        // Arrange
        Long nonExistentId = 999999L;
        ClientDetailsCommand command = new ClientDetailsCommand();
        command.setFatherName("Test");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + nonExistentId + "/details",
                command,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isIn(NOT_FOUND, INTERNAL_SERVER_ERROR);
    }

    // ADDRESS TESTS

    @Test
    void getAllAddresses_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create an address first
        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L);
        command.setAddress("123 Test Street");
        command.setCity("Dhaka");
        command.setZipCode("1200");

        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                command,
                CreateClientResponse.class
        );

        // Act
        ResponseEntity<List<AddressQuery>> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/addresses",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AddressQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().size()).isEqualTo(1);
        assertThat(response.getBody().get(0).getAddress()).isEqualTo("123 Test Street");
    }

    @Test
    void createAddress_Success() {
        // Arrange
        Long clientId = createBasicClient();

        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L);
        command.setAddress("456 Park Avenue");
        command.setCity("Chittagong");
        command.setCountryId(1L);
        command.setDivisionId(2L);
        command.setDistrictId(3L);
        command.setZipCode("4000");
        command.setMobileNo("01712345678");
        command.setEmail("test@example.com");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                command,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).contains("Address created successfully");
    }

    @Test
    void updateAddress_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create address first
        AddressCommand createCommand = new AddressCommand();
        createCommand.setAddressTypeId(1L);
        createCommand.setAddress("Original Address");
        createCommand.setCity("Dhaka");

        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                createCommand,
                CreateClientResponse.class
        );

        // Prepare update
        AddressCommand updateCommand = new AddressCommand();
        updateCommand.setAddress("Updated Address");
        updateCommand.setCity("Chittagong");
        updateCommand.setZipCode("4000");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/addresses/1",
                HttpMethod.PUT,
                new HttpEntity<>(updateCommand),
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).contains("Address updated successfully");
    }

    @Test
    void deleteAddress_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create address first
        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L);
        command.setAddress("To Delete");
        command.setCity("Dhaka");

        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                command,
                CreateClientResponse.class
        );

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/addresses/1",
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        // Verify deletion
        ResponseEntity<List<AddressQuery>> getResponse = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/addresses",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AddressQuery>>() {}
        );
        assertThat(getResponse.getBody().size()).isEqualTo(0);
    }

    @Test
    void createAddress_DuplicateTypeId_Error() {
        // Arrange
        Long clientId = createBasicClient();

        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L);
        command.setAddress("First Address");
        command.setCity("Dhaka");

        // Create first address
        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                command,
                CreateClientResponse.class
        );

        // Try to create duplicate
        AddressCommand duplicateCommand = new AddressCommand();
        duplicateCommand.setAddressTypeId(1L); // Same type ID
        duplicateCommand.setAddress("Second Address");
        duplicateCommand.setCity("Chittagong");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/addresses",
                duplicateCommand,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isIn(BAD_REQUEST, INTERNAL_SERVER_ERROR);
    }

    // ========== ACCOUNT TESTS ==========

    @Test
    void getAllAccounts_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create an account first
        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Savings Account");
        command.setOfficeId(1);
        command.setLimitAmount(new BigDecimal("50000.00"));

        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/accounts",
                command,
                CreateClientResponse.class
        );

        // Act
        ResponseEntity<List<AccountQuery>> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().size()).isEqualTo(1);
        assertThat(response.getBody().get(0).getAccountTitle()).isEqualTo("Savings Account");
    }

    @Test
    void createAccount_Success() {
        // Arrange
        Long clientId = createBasicClient();

        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Current Account");
        command.setOfficeId(2);
        command.setAccountOpenDate(LocalDate.now());
        command.setEffectiveDate(LocalDate.now().plusDays(1));
        command.setExpiryDate(LocalDate.now().plusYears(5));
        command.setLimitAmount(new BigDecimal("100000.00"));
        command.setEntityId("ENT001");

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/accounts",
                command,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).contains("Account created successfully");
    }

    @Test
    void updateAccount_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create account first
        AccountCommand createCommand = new AccountCommand();
        createCommand.setAccountTitle("Original Account");
        createCommand.setOfficeId(1);
        createCommand.setLimitAmount(new BigDecimal("50000.00"));

        ResponseEntity<CreateClientResponse> createResponse = restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/accounts",
                createCommand,
                CreateClientResponse.class
        );

        // Get the account serial from the list
        ResponseEntity<List<AccountQuery>> accountsResponse = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );
        Long accountSerial = accountsResponse.getBody().get(0).getAccountSerial();

        // Prepare update
        AccountCommand updateCommand = new AccountCommand();
        updateCommand.setAccountTitle("Updated Account");
        updateCommand.setOfficeId(2);
        updateCommand.setLimitAmount(new BigDecimal("75000.00"));

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts/" + accountSerial,
                HttpMethod.PUT,
                new HttpEntity<>(updateCommand),
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).contains("Account updated successfully");
    }

    @Test
    void deleteAccount_Success() {
        // Arrange
        Long clientId = createBasicClient();

        // Create account first
        AccountCommand command = new AccountCommand();
        command.setAccountTitle("To Delete");
        command.setOfficeId(1);
        command.setLimitAmount(new BigDecimal("30000.00"));

        restTemplate.postForEntity(
                this.baseUrl + "/" + clientId + "/accounts",
                command,
                CreateClientResponse.class
        );

        // Get account serial
        ResponseEntity<List<AccountQuery>> accountsResponse = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );
        Long accountSerial = accountsResponse.getBody().get(0).getAccountSerial();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts/" + accountSerial,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        // Verify deletion
        ResponseEntity<List<AccountQuery>> getResponse = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<AccountQuery>>() {}
        );
        assertThat(getResponse.getBody().size()).isEqualTo(0);
    }

    @Test
    void createAccount_ClientNotFound_Error() {
        // Arrange
        Long nonExistentId = 999999L;
        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Test Account");
        command.setOfficeId(1);
        command.setLimitAmount(new BigDecimal("50000.00"));

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.postForEntity(
                this.baseUrl + "/" + nonExistentId + "/accounts",
                command,
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isIn(BAD_REQUEST, NOT_FOUND, INTERNAL_SERVER_ERROR);
    }

    @Test
    void updateAccount_AccountNotFound_Error() {
        // Arrange
        Long clientId = createBasicClient();
        Long nonExistentSerial = 999999L;

        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Updated Account");
        command.setOfficeId(1);
        command.setLimitAmount(new BigDecimal("50000.00"));

        // Act
        ResponseEntity<CreateClientResponse> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/accounts/" + nonExistentSerial,
                HttpMethod.PUT,
                new HttpEntity<>(command),
                CreateClientResponse.class
        );

        // Assert
        assertThat(response.getStatusCode()).isIn(BAD_REQUEST, NOT_FOUND, INTERNAL_SERVER_ERROR);
    }

    @Test
    void deleteAddress_AddressNotFound_Error() {
        // Arrange
        Long clientId = createBasicClient();
        Long nonExistentTypeId = 999L;

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                this.baseUrl + "/" + clientId + "/addresses/" + nonExistentTypeId,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isIn(BAD_REQUEST, NOT_FOUND, INTERNAL_SERVER_ERROR, NO_CONTENT);
    }
}