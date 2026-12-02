package bank_application.serviceimplementation;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank_application.dto.*;
import bank_application.entity.*;
import bank_application.repository.*;
import bank_application.service.TransactionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    // ================= DEPOSIT =================

    @Override
    @Transactional
    public TransactionResult deposit(
            Long userId, DepositRequest request) {

        BigDecimal amount = request.getAmount();

        validateAmount(amount);

        Account account = getLockedAccount(
                request.getAccountNumber());

        verifyOwnership(account, userId);

        BigDecimal newBalance =
                account.getBalance().add(amount);

        account.setBalance(newBalance);

        accountRepository.save(account);

        saveTransaction(
                account,
                TransactionType.DEPOSIT,
                amount
        );

        return successResult(account, "Deposit successful");
    }

    // ================= WITHDRAWAL =================

    @Override
    @Transactional
    public TransactionResult withdraw(
            Long userId, WithdrawalRequest request) {

        BigDecimal amount = request.getAmount();

        validateAmount(amount);

        Account account = getLockedAccount(
                request.getAccountNumber());

        verifyOwnership(account, userId);

        BigDecimal currentBalance = account.getBalance();

        BigDecimal minimumBalance =
                account.getAccountType().getMinimumBalance();

        // Check available balance
        if (amount.compareTo(currentBalance) > 0) {

            throw new IllegalArgumentException(
                    "Insufficient balance");
        }

        BigDecimal remainingBalance =
                currentBalance.subtract(amount);

        // Minimum balance warning
        if (remainingBalance.compareTo(minimumBalance) < 0
                && !request.isConfirmWithdrawal()) {

            return new TransactionResult(
                    false,
                    true,
                    "Minimum balance must be maintained. "
                    + "Charges may apply. Confirm withdrawal.",
                    currentBalance,
                    remainingBalance,
                    minimumBalance
            );
        }

        // Complete withdrawal
        account.setBalance(remainingBalance);

        accountRepository.save(account);

        saveTransaction(
                account,
                TransactionType.WITHDRAWAL,
                amount
        );

        return successResult(account, "Withdrawal successful");
    }

    // ================= FUND TRANSFER =================

    @Override
    @Transactional
    public TransactionResult transfer(
            Long userId, TransferRequest request) {

        BigDecimal amount = request.getAmount();

        validateAmount(amount);

        String fromNumber = request.getFromAccountNumber();
        String toNumber = request.getToAccountNumber();

        // Prevent transfer to same account
        if (fromNumber.equals(toNumber)) {

            throw new IllegalArgumentException(
                    "Cannot transfer to the same account");
        }

        // Lock accounts in consistent order
        boolean senderFirst =
                fromNumber.compareTo(toNumber) < 0;

        Account first = getLockedAccount(
                senderFirst ? fromNumber : toNumber);

        Account second = getLockedAccount(
                senderFirst ? toNumber : fromNumber);

        Account sender = senderFirst ? first : second;

        Account receiver = senderFirst ? second : first;

        verifyOwnership(sender, userId);

        BigDecimal senderBalance = sender.getBalance();

        BigDecimal minimumBalance =
                sender.getAccountType().getMinimumBalance();

        // Check sender balance
        if (amount.compareTo(senderBalance) > 0) {

            throw new IllegalArgumentException(
                    "Insufficient balance");
        }

        BigDecimal remainingBalance =
                senderBalance.subtract(amount);

        // Minimum balance warning
        if (remainingBalance.compareTo(minimumBalance) < 0
                && !request.isConfirmTransfer()) {

            return new TransactionResult(
                    false,
                    true,
                    "Minimum balance must be maintained. "
                    + "Charges may apply. Confirm transfer.",
                    senderBalance,
                    remainingBalance,
                    minimumBalance
            );
        }

        // Deduct from sender
        sender.setBalance(remainingBalance);

        // Add to receiver
        receiver.setBalance(
                receiver.getBalance().add(amount));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        // Sender transaction
        saveTransaction(
                sender,
                TransactionType.TRANSFER_OUT,
                amount
        );

        // Receiver transaction
        saveTransaction(
                receiver,
                TransactionType.TRANSFER_IN,
                amount
        );

        return successResult(sender, "Transfer successful");
    }

    // ================= MINI STATEMENT =================

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getMiniStatement(
            Long userId, String accountNumber) {

        Account account = getOwnedAccount(
                userId, accountNumber);

        return transactionRepository
                .findTop5ByAccountIdOrderByTransactionDateDescIdDesc(
                        account.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= TRANSACTION HISTORY =================

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(
            Long userId,
            String accountNumber,
            Pageable pageable) {

        Account account = getOwnedAccount(
                userId, accountNumber);

        return transactionRepository
                .findByAccountIdOrderByTransactionDateDescIdDesc(
                        account.getId(), pageable)
                .map(this::mapToResponse);
    }

    // ================= HELPER METHODS =================

    // Validate amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (amount.scale() > 2) {

            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places");
        }
    }

    // Retrieve account with write lock
    private Account getLockedAccount(String accountNumber) {

        return accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found"));
    }

    // Verify account ownership
    private void verifyOwnership(Account account, Long userId) {

        if (!account.getOwner().getId().equals(userId)) {

            throw new IllegalArgumentException(
                    "Account not found");
        }
    }

    // Retrieve customer-owned account
    private Account getOwnedAccount(
            Long userId, String accountNumber) {

        return accountRepository
                .findByAccountNumberAndOwnerId(
                        accountNumber, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found"));
    }

    // Save transaction record
    private void saveTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount) {

        Transaction transaction = new Transaction();

        transaction.setAccount(account);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());

        transactionRepository.save(transaction);
    }

    // Create successful response
    private TransactionResult successResult(
            Account account, String message) {

        return new TransactionResult(
                true,
                false,
                message,
                account.getBalance(),
                account.getBalance(),
                account.getAccountType().getMinimumBalance()
        );
    }

    // Convert entity into DTO
    private TransactionResponse mapToResponse(
            Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getAccountNumber(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getTransactionDate()
        );
    }
}