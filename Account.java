package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private final String accountNumber;
    private final String holderName;
    private BigDecimal balance = BigDecimal.ZERO;
    private final List<Transaction> history = new ArrayList<>();

    protected Account(String accountNumber, String holderName) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name is required");
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName.trim();
    }

    /** Lowest balance this type of account may reach. */
    protected abstract BigDecimal lowestAllowedBalance();

    public void deposit(BigDecimal amount) {
        validate(amount);
        add(amount, "DEPOSIT");
    }

    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        take(amount, "WITHDRAWAL");
    }

    /** Both balances stay unchanged if this throws. */
    public void transferTo(Account target, BigDecimal amount) throws InsufficientFundsException {
        if (target == null || target == this) {
            throw new IllegalArgumentException("Choose a different target account");
        }
        take(amount, "TRANSFER_OUT"); // all checks happen before any change
        target.add(amount, "TRANSFER_IN");
    }

    private void take(BigDecimal amount, String type) throws InsufficientFundsException {
        validate(amount);
        BigDecimal after = balance.subtract(amount);
        if (after.compareTo(lowestAllowedBalance()) < 0) {
            throw new InsufficientFundsException("Not allowed: balance cannot go below " + lowestAllowedBalance());
        }
        balance = after;
        history.add(new Transaction(LocalDateTime.now(), type, amount, balance));
    }

    protected void add(BigDecimal amount, String type) {
        balance = balance.add(amount);
        history.add(new Transaction(LocalDateTime.now(), type, amount, balance));
    }

    protected static void validate(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Use at most 2 decimal places");
        }
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public BigDecimal getBalance() { return balance; }
    public List<Transaction> getHistory() { return List.copyOf(history); }
}
