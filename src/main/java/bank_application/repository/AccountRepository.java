package bank_application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bank_application.entity.Account;
import bank_application.entity.AccountType;

@Repository
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    // Find account by account number
    Optional<Account> findByAccountNumber(String accountNumber);

    // Get all accounts belonging to a customer
    List<Account> findByOwnerId(Long ownerId);

    // Check account number uniqueness
    boolean existsByAccountNumber(String accountNumber);

    // Prevent duplicate account types
    boolean existsByOwnerIdAndAccountType(
            Long ownerId, AccountType accountType);

    // Verify account ownership
    Optional<Account> findByAccountNumberAndOwnerId(
            String accountNumber, Long ownerId);
}