package bank_application.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bank_application.entity.Transaction;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Retrieve latest five transactions
    List<Transaction>
        findTop5ByAccountIdOrderByTransactionDateDescIdDesc(
            Long accountId);

    // Retrieve paginated transaction history
    Page<Transaction>
        findByAccountIdOrderByTransactionDateDescIdDesc(
            Long accountId, Pageable pageable);
}