package com.leads.microcube.testproject.controller;

import com.leads.microcube.testproject.command.*;
import com.leads.microcube.testproject.contract.ClientService;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.query.GetClientResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
// Configure appropriately in production
public class ClientController {

  private final ClientService clientService;

  public ClientController(ClientService clientService) {
    this.clientService = clientService;
  }

  @PostMapping
  public ResponseEntity<CreateClientResponse> createClient(
      @Valid @RequestBody CreateClientRequest request) {
    CreateClientResponse response = clientService.createClient(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{clientId}")
  public ResponseEntity<GetClientResponse> getClient(
      @PathVariable Long clientId) {
    GetClientResponse response = clientService.getClientById(clientId);
    return ResponseEntity.ok(response);
  }

  @GetMapping
  public ResponseEntity<List<GetClientResponse>> getAllClients() {
    List<GetClientResponse> clients = clientService.getAllClients();
    return ResponseEntity.ok(clients);
  }

  @PutMapping("/{clientId}")
  public ResponseEntity<CreateClientResponse> updateClient(
      @PathVariable Long clientId,
      @Valid @RequestBody CreateClientRequest request) {
    CreateClientResponse response = clientService.updateClient(clientId, request);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{clientId}")
  public ResponseEntity<Void> deleteClient(@PathVariable Long clientId) {
    clientService.deleteClient(clientId);
    return ResponseEntity.noContent().build();
  }

  // Client Details endpoints
  @PostMapping("/{clientId}/details")
  public ResponseEntity<CreateClientResponse> createClientDetails(
          @PathVariable Long clientId,
          @Valid @RequestBody ClientDetailsCommand command) {
    CreateClientResponse response = clientService.createOrUpdateClientDetails(clientId, command);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/{clientId}/addresses")
  public ResponseEntity<List<AddressQuery>> getAllAddresses(@PathVariable Long clientId) {
    List<AddressQuery> addresses = clientService.getAllAddresses(clientId);
    return ResponseEntity.ok(addresses);
  }

  @PutMapping("/{clientId}/details")
  public ResponseEntity<CreateClientResponse> updateClientDetails(
          @PathVariable Long clientId,
          @Valid @RequestBody ClientDetailsCommand command) {
    CreateClientResponse response = clientService.createOrUpdateClientDetails(clientId, command);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/{clientId}/addresses")
  public ResponseEntity<CreateClientResponse> createAddress(
          @PathVariable Long clientId,
          @Valid @RequestBody AddressCommand command) {
    CreateClientResponse response = clientService.createAddress(clientId, command);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PutMapping("/{clientId}/addresses/{typeId}")
  public ResponseEntity<CreateClientResponse> updateAddress(
          @PathVariable Long clientId,
          @PathVariable Long typeId,
          @Valid @RequestBody AddressCommand command) {
    CreateClientResponse response = clientService.updateAddress(clientId, typeId, command);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{clientId}/addresses/{typeId}")
  public ResponseEntity<Void> deleteAddress(
          @PathVariable Long clientId,
          @PathVariable Long typeId) {
    clientService.deleteAddress(clientId, typeId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{clientId}/accounts")
  public ResponseEntity<CreateClientResponse> createAccount(
          @PathVariable Long clientId,
          @Valid @RequestBody AccountCommand command) {
    CreateClientResponse response = clientService.createAccount(clientId, command);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }


  @GetMapping("/{clientId}/accounts")
  public ResponseEntity<List<AccountQuery>> getAllAccounts(@PathVariable Long clientId) {
    List<AccountQuery> accounts = clientService.getAllAccounts(clientId);
    return ResponseEntity.ok(accounts);
  }

  @PutMapping("/{clientId}/accounts/{serial}")
  public ResponseEntity<CreateClientResponse> updateAccount(
          @PathVariable Long clientId,
          @PathVariable Long serial,
          @Valid @RequestBody AccountCommand command) {
    CreateClientResponse response = clientService.updateAccount(clientId, serial, command);
    return ResponseEntity.ok(response);
  }
  @DeleteMapping("/{clientId}/accounts/{serial}")
  public ResponseEntity<Void> deleteAccount(
          @PathVariable Long clientId,
          @PathVariable Long serial) {
    clientService.deleteAccount(clientId, serial);
    return ResponseEntity.noContent().build();
  }
}
