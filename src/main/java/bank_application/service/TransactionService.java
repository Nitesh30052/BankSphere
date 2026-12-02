package bank_application.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import bank_application.dto.DepositRequest;
import bank_application.dto.WithdrawalRequest;
import bank_application.dto.TransferRequest;
import bank_application.dto.TransactionResult;
import bank_application.dto.TransactionResponse;

public interface TransactionService {

    // Deposit money
    TransactionResult deposit(
            Long userId, DepositRequest request);

    // Withdraw money
    TransactionResult withdraw(
            Long userId, WithdrawalRequest request);

    // Transfer money
    TransactionResult transfer(
            Long userId, TransferRequest request);

    // Retrieve latest five transactions
    List<TransactionResponse> getMiniStatement(
            Long userId, String accountNumber);

    // Retrieve paginated transaction history
    Page<TransactionResponse> getTransactionHistory(
            Long userId,
            String accountNumber,
            Pageable pageable);
}