package bank_application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepositRequest {

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "[19][0-9]{11}",
             message = "Invalid account number")
    private String accountNumber;

    @NotNull(message = "Amount is required")
    @Positive(message = "Deposit amount must be positive")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal amount;
}