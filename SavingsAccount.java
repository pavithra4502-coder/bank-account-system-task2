package bank;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends Account {
    public static final BigDecimal MINIMUM_BALANCE = new BigDecimal("1000");
    public static final BigDecimal INTEREST_RATE = new BigDecimal("0.04");

    public SavingsAccount(String number, String holder, BigDecimal openingDeposit) {
        super(number, holder);
        validate(openingDeposit);
        if (openingDeposit.compareTo(MINIMUM_BALANCE) < 0) {
            throw new IllegalArgumentException("Opening deposit must be at least " + MINIMUM_BALANCE);
        }
        deposit(openingDeposit);
    }

    /** Adds one year of interest. */
    public void applyInterest() {
        BigDecimal interest = getBalance().multiply(INTEREST_RATE).setScale(2, RoundingMode.HALF_UP);
        add(interest, "INTEREST");
    }

    @Override
    protected BigDecimal lowestAllowedBalance() { return MINIMUM_BALANCE; }
}
