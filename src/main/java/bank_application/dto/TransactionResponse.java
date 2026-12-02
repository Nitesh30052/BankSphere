package bank_application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import bank_application.entity.TransactionType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private Long id;

    private String accountNumber;

    private TransactionType transactionType;

    private BigDecimal amount;

    private BigDecimal balanceAfter;

    private LocalDateTime transactionDate;
}