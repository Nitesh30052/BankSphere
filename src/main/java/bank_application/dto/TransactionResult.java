package bank_application.dto;

import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResult {

    private boolean success;

    private boolean confirmationRequired;

    private String message;

    private BigDecimal currentBalance;

    private BigDecimal projectedBalance;

    private BigDecimal minimumBalance;
}