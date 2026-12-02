package bank_application.serviceimplementation;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank_application.dto.*;
import bank_application.entity.*;
import bank_application.repository.*;
import bank_application.service.AccountService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    private final SecureRandom random = new SecureRandom();

    // Open a new bank account
    @Override
    @Transactional
    public AccountResponse openAccount(
            Long userId, CreateAccountRequest request) {

        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"));

        if (owner.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Only customers can open bank accounts");
        }

        AccountType accountType = request.getAccountType();

        BigDecimal initialDeposit = request.getInitialDeposit();

        if (accountType == null || initialDeposit == null) {
            throw new IllegalArgumentException(
                    "Account type and initial deposit are required");
        }

        BigDecimal minimumBalance =
                accountType.getMinimumBalance();

        // Prevent duplicate account types
        if (accountRepository.existsByOwnerIdAndAccountType(
                userId, accountType)) {

            throw new IllegalArgumentException(
                    "You already have a " + accountType + " account");
        }

        // Validate opening balance
        if (initialDeposit.compareTo(minimumBalance) < 0) {

            throw new IllegalArgumentException(
                    "Minimum opening balance is Rs. "
                            + minimumBalance);
        }

        Account account = new Account();

        account.setAccountNumber(
                generateAccountNumber(accountType));

        account.setAccountType(accountType);
        account.setBalance(initialDeposit);
        account.setOwner(owner);

        Account savedAccount = accountRepository.save(account);

        // Record initial deposit
        Transaction transaction = new Transaction();

        transaction.setAccount(savedAccount);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(initialDeposit);
        transaction.setBalanceAfter(initialDeposit);

        transactionRepository.save(transaction);

        return mapToResponse(savedAccount);
    }

    // Generate unique 12-digit account number
    private String generateAccountNumber(AccountType accountType) {

        String accountNumber;

        do {

            StringBuilder number =
                    new StringBuilder(accountType.getPrefix());

            for (int i = 0; i < 11; i++) {
                number.append(random.nextInt(10));
            }

            accountNumber = number.toString();

        } while (
                accountRepository.existsByAccountNumber(accountNumber)
        );

        return accountNumber;
    }

    // Retrieve customer's accounts
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(Long userId) {

        return accountRepository.findByOwnerId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve a specific owned account
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getMyAccount(
            Long userId, String accountNumber) {

        Account account = accountRepository
                .findByAccountNumberAndOwnerId(
                        accountNumber, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found"));

        return mapToResponse(account);
    }

    // Retrieve all accounts for admin
    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> getAllAccounts(Pageable pageable) {

        return accountRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    // Convert entity into DTO
    private AccountResponse mapToResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOwner().getUsername(),
                account.getAccountType(),
                account.getBalance(),
                account.getAccountType().getMinimumBalance()
        );
    }
}