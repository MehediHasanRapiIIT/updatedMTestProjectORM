package com.leads.microcube.testproject.implementation;

import com.leads.microcube.testproject.contract.AddressAccountService;
import com.leads.microcube.testproject.mapper.AccountMapper;
import com.leads.microcube.testproject.mapper.AddressMapper;
import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;
import com.leads.microcube.testproject.repository.AccountDetailsRepository;
import com.leads.microcube.testproject.repository.AddressDetailsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressAccountServiceImpl implements AddressAccountService {

    private final AddressDetailsRepository addressDetailsRepository;
    private final AccountDetailsRepository accountDetailsRepository;
    private final AddressMapper addressMapper;
    private final AccountMapper accountMapper;

    public AddressAccountServiceImpl(
            AddressDetailsRepository addressDetailsRepository,
            AccountDetailsRepository accountDetailsRepository,
            AddressMapper addressMapper,
            AccountMapper accountMapper) {
        this.addressDetailsRepository = addressDetailsRepository;
        this.accountDetailsRepository = accountDetailsRepository;
        this.addressMapper = addressMapper;
        this.accountMapper = accountMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressQuery> getAllAddresses() {
        return addressDetailsRepository.findAll().stream()
                .map(addressMapper::toQuery)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountQuery> getAllAccounts() {
        return accountDetailsRepository.findAll().stream()
                .map(accountMapper::toQuery)
                .collect(Collectors.toList());
    }
}
