package bank_application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @NotBlank(message = "Sender account number is required")
    @Pattern(regexp = "[19][0-9]{11}",
             message = "Invalid sender account number")
    private String fromAccountNumber;

    @NotBlank(message = "Receiver account number is required")
    @Pattern(regexp = "[19][0-9]{11}",
             message = "Invalid receiver account number")
    private String toAccountNumber;

    @NotNull(message = "Transfer amount is required")
    @Positive(message = "Transfer amount must be positive")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal amount;

    private boolean confirmTransfer = false;
}