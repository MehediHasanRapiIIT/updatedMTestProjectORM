package com.leads.microcube.testproject.contract;


import com.leads.microcube.testproject.query.AccountQuery;
import com.leads.microcube.testproject.query.AddressQuery;

import java.util.List;

public interface AddressAccountService {
    List<AddressQuery> getAllAddresses();
    List<AccountQuery> getAllAccounts();
}
