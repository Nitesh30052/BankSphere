package bank_application.entity;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum AccountType {

    SAVINGS("1", new BigDecimal("1000")),
    CURRENT("9", new BigDecimal("5000"));

    private final String prefix;
    private final BigDecimal minimumBalance;
}