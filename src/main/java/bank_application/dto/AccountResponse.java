package bank_application.dto;

import java.math.BigDecimal;

import bank_application.entity.AccountType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {

    private Long id;

    private String accountNumber;

    private String ownerName;

    private AccountType accountType;

    private BigDecimal balance;

    private BigDecimal minimumBalance;
}