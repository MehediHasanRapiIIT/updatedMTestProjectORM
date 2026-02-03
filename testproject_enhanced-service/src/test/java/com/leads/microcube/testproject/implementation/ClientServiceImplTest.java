package com.leads.microcube.testproject.implementation;

import com.leads.microcube.testproject.command.AccountCommand;
import com.leads.microcube.testproject.command.AddressCommand;
import com.leads.microcube.testproject.command.ClientDetailsCommand;
import com.leads.microcube.testproject.command.CreateClientRequest;
import com.leads.microcube.testproject.command.CreateClientResponse;
import com.leads.microcube.testproject.contract.ClientService;
import com.leads.microcube.testproject.entity.AccountDetails;
import com.leads.microcube.testproject.entity.AddressDetails;
import com.leads.microcube.testproject.entity.Client;
import com.leads.microcube.testproject.entity.ClientDetails;
import com.leads.microcube.testproject.mapper.AccountMapper;
import com.leads.microcube.testproject.mapper.AddressMapper;
import com.leads.microcube.testproject.mapper.ClientDetailsMapper;
import com.leads.microcube.testproject.mapper.ClientMapper;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.query.GetClientResponse;
import com.leads.microcube.testproject.repository.ClientRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ClientMapper clientMapper;
    @Mock
    private ClientDetailsMapper clientDetailsMapper;
    @Mock
    private AddressMapper addressMapper;
    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private CreateClientRequest createClientRequest;
    private GetClientResponse getClientResponse;
    private ClientDetails clientDetails;
    private AddressDetails addressDetails;
    private AccountDetails accountDetails;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setClientId(1L);
        client.setClientName("Test Client");
        client.setAddresses(new ArrayList<>());
        client.setAccounts(new ArrayList<>());

        clientDetails = new ClientDetails();
        clientDetails.setClientId(1L);
        clientDetails.setFatherName("Father Name");
        clientDetails.setMotherName("Mother Name");
        clientDetails.setGender("Male");
        clientDetails.setNid("1234567890");

        addressDetails = new AddressDetails();
        addressDetails.setClientId(1L);
        addressDetails.setAddressTypeId(1L);
        addressDetails.setAddress("123 Test Street");
        addressDetails.setCity("Test City");
        addressDetails.setZipCode("12345");

        accountDetails = new AccountDetails();
        accountDetails.setAccountSerial(1L);
        accountDetails.setAccountNumber("ACC123456");
        accountDetails.setAccountTitle("Savings Account");
        accountDetails.setLimitAmount(new BigDecimal("50000.00"));

        createClientRequest = new CreateClientRequest();
        createClientRequest.setClientName("Test Client");
        createClientRequest.setClientDetails(new ClientDetailsCommand());
        createClientRequest.setAddresses(new ArrayList<>());
        createClientRequest.setAccounts(new ArrayList<>());

        getClientResponse = new GetClientResponse();
        getClientResponse.setClientId(1L);
        getClientResponse.setClientName("Test Client");
    }


    @Test
    void createClient_Success() {
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(clientDetailsMapper.toEntity(any(ClientDetailsCommand.class), any())).thenReturn(new ClientDetails());

        CreateClientResponse response = clientService.createClient(createClientRequest);

        assertNotNull(response);
        assertEquals(1L, response.getClientId());
        assertEquals("SUCCESS", response.getStatus());
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void getClientById_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toResponse(client)).thenReturn(getClientResponse);

        GetClientResponse response = clientService.getClientById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getClientId());
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void getClientById_NotFound() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        GetClientResponse response = clientService.getClientById(1L);

        assertNull(response);
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void getAllClients_Success() {
        List<Client> clients = List.of(client);
        when(clientRepository.findAll()).thenReturn(clients);
        when(clientMapper.toResponse(any(Client.class))).thenReturn(getClientResponse);

        List<GetClientResponse> responses = clientService.getAllClients();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void updateClient_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        ClientDetailsCommand detailsCommand = new ClientDetailsCommand();
        detailsCommand.setFatherName("Father");
        createClientRequest.setClientDetails(detailsCommand);

        CreateClientResponse response = clientService.updateClient(1L, createClientRequest);

        assertNotNull(response);
        assertEquals(1L, response.getClientId());
        assertEquals("SUCCESS", response.getStatus());
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void deleteClient_Success() {
        doNothing().when(clientRepository).deleteById(1L);

        clientService.deleteClient(1L);

        verify(clientRepository, times(1)).deleteById(1L);
    }



    @Test
    void createOrUpdateClientDetails_CreateNew_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        ClientDetailsCommand command = new ClientDetailsCommand();
        command.setFatherName("Father Name");
        command.setMotherName("Mother Name");
        command.setGender("Male");
        command.setNid("1234567890");

        CreateClientResponse response = clientService.createOrUpdateClientDetails(1L, command);

        assertNotNull(response);
        assertEquals(1L, response.getClientId());
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getMessage().contains("Client details saved successfully"));
        verify(clientRepository, times(1)).findById(1L);
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void createOrUpdateClientDetails_UpdateExisting_Success() {
        client.setClientDetails(clientDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        ClientDetailsCommand command = new ClientDetailsCommand();
        command.setFatherName("Updated Father");
        command.setMotherName("Updated Mother");

        CreateClientResponse response = clientService.createOrUpdateClientDetails(1L, command);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void createOrUpdateClientDetails_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        ClientDetailsCommand command = new ClientDetailsCommand();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.createOrUpdateClientDetails(1L, command);
        });

        assertTrue(exception.getMessage().contains("Client not found"));
        verify(clientRepository, times(1)).findById(1L);
        verify(clientRepository, never()).save(any(Client.class));
    }

    // Address Tests

    @Test
    void getAllAddresses_Success() {
        client.getAddresses().add(addressDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(addressMapper.toQuery(any(AddressDetails.class))).thenReturn(new AddressQuery());

        List<AddressQuery> addresses = clientService.getAllAddresses(1L);

        assertNotNull(addresses);
        assertEquals(1, addresses.size());
        verify(clientRepository, times(1)).findById(1L);
        verify(addressMapper, times(1)).toQuery(any(AddressDetails.class));
    }

    @Test
    void getAllAddresses_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.getAllAddresses(1L);
        });

        assertTrue(exception.getMessage().contains("Client not found"));
    }

    @Test
    void createAddress_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(addressMapper.toEntity(any(AddressCommand.class), any())).thenReturn(addressDetails);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L);
        command.setAddress("123 Test Street");
        command.setCity("Test City");

        CreateClientResponse response = clientService.createAddress(1L, command);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getMessage().contains("Address created successfully"));
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void createAddress_DuplicateTypeId_ThrowsException() {
        client.getAddresses().add(addressDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        AddressCommand command = new AddressCommand();
        command.setAddressTypeId(1L); // Same as existing

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.createAddress(1L, command);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void updateAddress_Success() {
        client.getAddresses().add(addressDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        AddressCommand command = new AddressCommand();
        command.setAddress("Updated Address");
        command.setCity("Updated City");

        CreateClientResponse response = clientService.updateAddress(1L, 1L, command);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getMessage().contains("Address updated successfully"));
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void updateAddress_AddressNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        AddressCommand command = new AddressCommand();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.updateAddress(1L, 999L, command);
        });

        assertTrue(exception.getMessage().contains("Address not found"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void deleteAddress_Success() {
        client.getAddresses().add(addressDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        clientService.deleteAddress(1L, 1L);

        verify(clientRepository, times(1)).save(any(Client.class));
        assertEquals(0, client.getAddresses().size());
    }

    @Test
    void deleteAddress_AddressNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.deleteAddress(1L, 999L);
        });

        assertTrue(exception.getMessage().contains("Address not found"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    //Account Tests

    @Test
    void getAllAccounts_Success() {
        client.getAccounts().add(accountDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountMapper.toQuery(any(AccountDetails.class))).thenReturn(new AccountQuery());

        List<AccountQuery> accounts = clientService.getAllAccounts(1L);

        assertNotNull(accounts);
        assertEquals(1, accounts.size());
        verify(clientRepository, times(1)).findById(1L);
        verify(accountMapper, times(1)).toQuery(any(AccountDetails.class));
    }

    @Test
    void getAllAccounts_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.getAllAccounts(1L);
        });

        assertTrue(exception.getMessage().contains("Client not found"));
    }

    @Test
    void createAccount_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountMapper.toEntity(any(AccountCommand.class), any())).thenReturn(accountDetails);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Savings Account");
        command.setLimitAmount(new BigDecimal("50000.00"));

        CreateClientResponse response = clientService.createAccount(1L, command);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getMessage().contains("Account created successfully"));
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void createAccount_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        AccountCommand command = new AccountCommand();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.createAccount(1L, command);
        });

        assertTrue(exception.getMessage().contains("Client not found"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void updateAccount_Success() {
        client.getAccounts().add(accountDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        AccountCommand command = new AccountCommand();
        command.setAccountTitle("Updated Account");
        command.setLimitAmount(new BigDecimal("75000.00"));
        command.setOfficeId(2);

        CreateClientResponse response = clientService.updateAccount(1L, 1L, command);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getMessage().contains("Account updated successfully"));
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void updateAccount_AccountNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        AccountCommand command = new AccountCommand();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.updateAccount(1L, 999L, command);
        });

        assertTrue(exception.getMessage().contains("Account not found"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void deleteAccount_Success() {
        client.getAccounts().add(accountDetails);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        clientService.deleteAccount(1L, 1L);

        verify(clientRepository, times(1)).save(any(Client.class));
        assertEquals(0, client.getAccounts().size());
    }

    @Test
    void deleteAccount_AccountNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.deleteAccount(1L, 999L);
        });

        assertTrue(exception.getMessage().contains("Account not found"));
        verify(clientRepository, never()).save(any(Client.class));
    }

}