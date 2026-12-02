package bank_application.dto;

import java.math.BigDecimal;

import bank_application.entity.AccountType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @NotNull(message = "Initial deposit is required")
    @Positive(message = "Initial deposit must be positive")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal initialDeposit;
}