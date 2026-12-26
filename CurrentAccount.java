package bank;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    public static final BigDecimal OVERDRAFT_LIMIT = new BigDecimal("10000");

    public CurrentAccount(String number, String holder, BigDecimal openingDeposit) {
        super(number, holder);
        if (openingDeposit.signum() != 0) deposit(openingDeposit); // may open with 0
    }

    @Override
    protected BigDecimal lowestAllowedBalance() { return OVERDRAFT_LIMIT.negate(); }
}
