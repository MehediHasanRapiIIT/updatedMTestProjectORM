package com.leads.microcube.testproject.implementation;

import com.leads.microcube.testproject.command.*;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

  private final ClientRepository clientRepository;
  private final ClientMapper clientMapper;
  private final ClientDetailsMapper clientDetailsMapper;
  private final AddressMapper addressMapper;
  private final AccountMapper accountMapper;

  public ClientServiceImpl(
      ClientRepository clientRepository,
      ClientMapper clientMapper,
      ClientDetailsMapper clientDetailsMapper,
      AddressMapper addressMapper,
      AccountMapper accountMapper) {
    this.clientRepository = clientRepository;
    this.clientMapper = clientMapper;
    this.clientDetailsMapper = clientDetailsMapper;
    this.addressMapper = addressMapper;
    this.accountMapper = accountMapper;
  }

  @Override
  @Transactional
  public CreateClientResponse createClient(CreateClientRequest request) {
    // Create client master record
    Client client = new Client();
    client.setClientName(request.getClientName());
    client.setRecordUserId("SYSTEM");

    // Link client details if provided
    if (request.getClientDetails() != null) {
      ClientDetails details = clientDetailsMapper.toEntity(request.getClientDetails(), null);
      details.setClient(client);
      client.setClientDetails(details);
    }

    // Link addresses if provided
    if (request.getAddresses() != null && !request.getAddresses().isEmpty()) {
      for (AddressCommand addressCmd : request.getAddresses()) {
        AddressDetails address = addressMapper.toEntity(addressCmd, null);
        address.setClient(client);
        address.setClientId(null); // Will be set by setClient or cascade if using standard mapping
        client.getAddresses().add(address);
      }
    }

    // Link accounts if provided
    if (request.getAccounts() != null && !request.getAccounts().isEmpty()) {
      for (AccountCommand accountCmd : request.getAccounts()) {
        AccountDetails account = accountMapper.toEntity(accountCmd, null);
        account.setClient(client);
        client.getAccounts().add(account);
      }
    }

    client = clientRepository.save(client);
    Long clientId = client.getClientId();

    return new CreateClientResponse(clientId, "Client created successfully with ID: " + clientId, "SUCCESS");
  }

  @Override
  public GetClientResponse getClientById(Long clientId) {
    Client client = clientRepository.findById(clientId).orElse(null);
    if (client == null)
      return null;

    GetClientResponse response = clientMapper.toResponse(client);

    // Fetch details
    if (client.getClientDetails() != null) {
      response.setClientDetails(clientDetailsMapper.toQuery(client.getClientDetails()));
    }

    // Fetch addresses
    response.setAddresses(client.getAddresses().stream()
        .map(addressMapper::toQuery)
        .collect(Collectors.toList()));

    // Fetch accounts
    response.setAccounts(client.getAccounts().stream()
        .map(accountMapper::toQuery)
        .collect(Collectors.toList()));

    return response;
  }

  @Override
  @Transactional(readOnly = true)
  public List<GetClientResponse> getAllClients() {
    return clientRepository.findAll().stream()
            .map(client -> {
              GetClientResponse response = clientMapper.toResponse(client);

              // Map client details
              if (client.getClientDetails() != null) {
                response.setClientDetails(clientDetailsMapper.toQuery(client.getClientDetails()));
              }

              // Map addresses
              response.setAddresses(client.getAddresses().stream()
                      .map(addressMapper::toQuery)
                      .collect(Collectors.toList()));

              // Map accounts
              response.setAccounts(client.getAccounts().stream()
                      .map(accountMapper::toQuery)
                      .collect(Collectors.toList()));

              return response;
            })
            .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CreateClientResponse updateClient(Long clientId, CreateClientRequest request) {
    Client client = clientRepository.findById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));
    client.setClientName(request.getClientName());
    client.setRecordUserId("SYSTEM");

    // Update details
    if (request.getClientDetails() != null) {
      ClientDetails details = client.getClientDetails();
      if (details == null) {
        details = new ClientDetails();
        details.setClient(client);
        client.setClientDetails(details);
      }
      details.setFatherName(request.getClientDetails().getFatherName());
      details.setMotherName(request.getClientDetails().getMotherName());
      details.setGender(request.getClientDetails().getGender());
      details.setDateOfBirth(request.getClientDetails().getDateOfBirth());
      details.setMaritalStatus(request.getClientDetails().getMaritalStatus());
      details.setSpouseName(request.getClientDetails().getSpouseName());
      details.setNid(request.getClientDetails().getNid());
      details.setRecordUserId("SYSTEM");
    }

    // Note: Addresses and accounts updates would go here too if needed.
    // clientRepository.save(client); // Optional in @Transactional, but keeps it
    // explicit

    return new CreateClientResponse(
        clientId,
        "Client updated successfully",
        "SUCCESS");
  }

  @Override
  @Transactional
  public void deleteClient(Long clientId) {
    clientRepository.deleteById(clientId);
  }

  @Override
  @Transactional
  public CreateClientResponse createOrUpdateClientDetails(Long clientId, ClientDetailsCommand command) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    ClientDetails details = client.getClientDetails();
    if (details == null) {
      details = new ClientDetails();
      details.setClient(client);
      client.setClientDetails(details);
    }

    details.setFatherName(command.getFatherName());
    details.setMotherName(command.getMotherName());
    details.setGender(command.getGender());
    details.setDateOfBirth(command.getDateOfBirth());
    details.setMaritalStatus(command.getMaritalStatus());
    details.setSpouseName(command.getSpouseName());
    details.setNid(command.getNid());
    details.setRecordUserId("SYSTEM");

    clientRepository.save(client);

    return new CreateClientResponse(
            clientId,
            "Client details saved successfully",
            "SUCCESS"
    );
  }

  @Override
  @Transactional(readOnly = true)
  public List<AddressQuery> getAllAddresses(Long clientId) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    return client.getAddresses().stream()
            .map(addressMapper::toQuery)
            .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CreateClientResponse createAddress(Long clientId, AddressCommand command) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    // Check if address with same type already exists
    boolean exists = client.getAddresses().stream()
            .anyMatch(addr -> addr.getAddressTypeId().equals(command.getAddressTypeId()));

    if (exists) {
      throw new RuntimeException("Address with type ID " + command.getAddressTypeId() + " already exists for this client");
    }

    AddressDetails address = addressMapper.toEntity(command, null);
    address.setClientId(clientId);
    address.setClient(client);
    address.setRecordUserId("SYSTEM");

    client.getAddresses().add(address);
    clientRepository.save(client);

    return new CreateClientResponse(
            clientId,
            "Address created successfully",
            "SUCCESS"
    );
  }

  @Override
  @Transactional
  public CreateClientResponse updateAddress(Long clientId, Long typeId, AddressCommand command) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    AddressDetails address = client.getAddresses().stream()
            .filter(addr -> addr.getAddressTypeId().equals(typeId))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Address not found with type ID: " + typeId));

    address.setAddress(command.getAddress());
    address.setCity(command.getCity());
    address.setCountryId(command.getCountryId());
    address.setDivisionId(command.getDivisionId());
    address.setDistrictId(command.getDistrictId());
    address.setThanaId(command.getThanaId());
    address.setZipCode(command.getZipCode());
    address.setMobileNo(command.getMobileNo());
    address.setEmail(command.getEmail());
    address.setRecordUserId("SYSTEM");

    clientRepository.save(client);

    return new CreateClientResponse(
            clientId,
            "Address updated successfully",
            "SUCCESS"
    );
  }

  @Override
  @Transactional
  public void deleteAddress(Long clientId, Long typeId) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    boolean removed = client.getAddresses().removeIf(
            addr -> addr.getAddressTypeId().equals(typeId)
    );

    if (!removed) {
      throw new RuntimeException("Address not found with type ID: " + typeId);
    }

    clientRepository.save(client);
  }

  @Override
  @Transactional(readOnly = true)
  public List<AccountQuery> getAllAccounts(Long clientId) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    return client.getAccounts().stream()
            .map(accountMapper::toQuery)
            .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CreateClientResponse createAccount(Long clientId, AccountCommand command) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    AccountDetails account = accountMapper.toEntity(command, null);
    account.setClient(client);
    account.setRecordUserId("SYSTEM");

    client.getAccounts().add(account);
    clientRepository.save(client);

    return new CreateClientResponse(
            clientId,
            "Account created successfully with serial: " + account.getAccountSerial(),
            "SUCCESS"
    );
  }


  @Override
  @Transactional
  public CreateClientResponse updateAccount(Long clientId, Long serial, AccountCommand command) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    AccountDetails account = client.getAccounts().stream()
            .filter(acc -> acc.getAccountSerial().equals(serial))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Account not found with serial: " + serial));

    account.setOfficeId(command.getOfficeId());
    account.setAccountTitle(command.getAccountTitle());
    account.setAccountOpenDate(command.getAccountOpenDate());
    account.setEffectiveDate(command.getEffectiveDate());
    account.setExpiryDate(command.getExpiryDate());
    account.setLimitAmount(command.getLimitAmount());
    account.setEntityId(command.getEntityId());
    account.setRecordUserId("SYSTEM");

    clientRepository.save(client);

    return new CreateClientResponse(
            clientId,
            "Account updated successfully",
            "SUCCESS"
    );
  }

  @Override
  @Transactional
  public void deleteAccount(Long clientId, Long serial) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

    boolean removed = client.getAccounts().removeIf(
            acc -> acc.getAccountSerial().equals(serial)
    );

    if (!removed) {
      throw new RuntimeException("Account not found with serial: " + serial);
    }

    clientRepository.save(client);
  }
}
