package com.leads.microcube.testproject.controller;


import com.leads.microcube.testproject.contract.AddressAccountService;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressAccountController {

    private final AddressAccountService addressAccountService;

    public AddressAccountController(AddressAccountService addressAccountService) {
        this.addressAccountService = addressAccountService;
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AddressQuery>> getAllAddresses() {
        List<AddressQuery> addresses = addressAccountService.getAllAddresses();
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountQuery>> getAllAccounts() {
        List<AccountQuery> accounts = addressAccountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
}
