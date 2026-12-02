package bank_application.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import bank_application.dto.AccountResponse;
import bank_application.dto.CreateAccountRequest;

public interface AccountService {

    // Open a new bank account
    AccountResponse openAccount(
            Long userId, CreateAccountRequest request);

    // Retrieve customer's accounts
    List<AccountResponse> getMyAccounts(Long userId);

    // Retrieve a specific account
    AccountResponse getMyAccount(
            Long userId, String accountNumber);

    // Retrieve all accounts for admin
    Page<AccountResponse> getAllAccounts(Pageable pageable);
}