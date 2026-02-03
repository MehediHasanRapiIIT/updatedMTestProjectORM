package com.leads.microcube.testproject.implementation;

import com.leads.microcube.testproject.entity.AccountDetails;
import com.leads.microcube.testproject.entity.AddressDetails;
import com.leads.microcube.testproject.mapper.AccountMapper;
import com.leads.microcube.testproject.mapper.AddressMapper;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.repository.AccountDetailsRepository;
import com.leads.microcube.testproject.repository.AddressDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressAccountServiceImplTest {

    @Mock
    private AddressDetailsRepository addressDetailsRepository;

    @Mock
    private AccountDetailsRepository accountDetailsRepository;

    @Mock
    private AddressMapper addressMapper;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AddressAccountServiceImpl addressAccountService;

    private AddressDetails addressDetails;
    private AccountDetails accountDetails;
    private AddressQuery addressQuery;
    private AccountQuery accountQuery;

    @BeforeEach
    void setUp() {
        // Setup Address Details
        addressDetails = new AddressDetails();
        addressDetails.setClientId(1L);
        addressDetails.setAddressTypeId(1L);
        addressDetails.setAddress("123 Main Street");
        addressDetails.setCity("Dhaka");

        // Setup Account Details
        accountDetails = new AccountDetails();
        accountDetails.setAccountSerial(1L);
        accountDetails.setAccountNumber("ACC123456");
        accountDetails.setAccountTitle("Savings Account");
        accountDetails.setLimitAmount(new BigDecimal("50000.00"));

        // Setup Query objects
        addressQuery = new AddressQuery();
        addressQuery.setAddress("123 Main Street");

        accountQuery = new AccountQuery();
        accountQuery.setAccountSerial(1L);
        accountQuery.setAccountNumber("ACC123456");
    }

    // ========== Address Tests ==========

    @Test
    void getAllAddresses_Success() {
        // Arrange
        List<AddressDetails> addressList = Arrays.asList(addressDetails);
        when(addressDetailsRepository.findAll()).thenReturn(addressList);
        when(addressMapper.toQuery(addressDetails)).thenReturn(addressQuery);

        // Act
        List<AddressQuery> result = addressAccountService.getAllAddresses();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("123 Main Street", result.get(0).getAddress());
        verify(addressDetailsRepository, times(1)).findAll();
        verify(addressMapper, times(1)).toQuery(addressDetails);
    }

    @Test
    void getAllAddresses_RepositoryThrowsException() {
        // Arrange
        when(addressDetailsRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            addressAccountService.getAllAddresses();
        });

        assertEquals("Database error", exception.getMessage());
        verify(addressDetailsRepository, times(1)).findAll();
        verify(addressMapper, never()).toQuery(any());
    }

    // ========== Account Tests ==========

    @Test
    void getAllAccounts_Success() {
        // Arrange
        List<AccountDetails> accountList = Arrays.asList(accountDetails);
        when(accountDetailsRepository.findAll()).thenReturn(accountList);
        when(accountMapper.toQuery(accountDetails)).thenReturn(accountQuery);

        // Act
        List<AccountQuery> result = addressAccountService.getAllAccounts();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ACC123456", result.get(0).getAccountNumber());
        verify(accountDetailsRepository, times(1)).findAll();
        verify(accountMapper, times(1)).toQuery(accountDetails);
    }

    @Test
    void getAllAccounts_RepositoryThrowsException() {
        // Arrange
        when(accountDetailsRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            addressAccountService.getAllAccounts();
        });

        assertEquals("Database error", exception.getMessage());
        verify(accountDetailsRepository, times(1)).findAll();
        verify(accountMapper, never()).toQuery(any());
    }
}