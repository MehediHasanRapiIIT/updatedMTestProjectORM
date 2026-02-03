package com.leads.microcube.testproject.contract;

import com.leads.microcube.testproject.command.*;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.query.GetClientResponse;

import java.util.List;

public interface ClientService {

  CreateClientResponse createClient(CreateClientRequest request);

  GetClientResponse getClientById(Long clientId);

  List<GetClientResponse> getAllClients();

  CreateClientResponse updateClient(Long clientId, CreateClientRequest request);

  void deleteClient(Long clientId);

  CreateClientResponse createOrUpdateClientDetails(Long clientId, ClientDetailsCommand command);

  List<AddressQuery> getAllAddresses(Long clientId);

  CreateClientResponse createAddress(Long clientId, AddressCommand command);

  CreateClientResponse updateAddress(Long clientId, Long typeId, AddressCommand command);

  void deleteAddress(Long clientId, Long typeId);

  List<AccountQuery> getAllAccounts(Long clientId);

  CreateClientResponse createAccount(Long clientId, AccountCommand command);

  CreateClientResponse updateAccount(Long clientId, Long serial, AccountCommand command);

  void deleteAccount(Long clientId, Long serial);
}
