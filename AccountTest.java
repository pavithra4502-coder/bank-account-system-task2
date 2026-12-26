package bank;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AccountTest {
    private static BigDecimal money(String v) { return new BigDecimal(v); }

    private static SavingsAccount savings(String v) { return new SavingsAccount("S", "Asha", money(v)); }

    private static CurrentAccount current(String v) { return new CurrentAccount("C", "Ravi", money(v)); }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), "was " + actual);
    }

    private static Transaction last(Account a) {
        return a.getHistory().get(a.getHistory().size() - 1);
    }

    private static void assertLast(Account a, String type, String amount, String after) {
        assertEquals(type, last(a).type());
        assertMoney(amount, last(a).amount());
        assertMoney(after, last(a).balanceAfter());
    }

    @Test
    void depositIncreasesBalanceAndIsRecorded() { // scenario 1
        SavingsAccount s = savings("5000");
        s.deposit(money("2000"));
        assertMoney("7000", s.getBalance());
        assertLast(s, "DEPOSIT", "2000", "7000");
    }

    @Test
    void withdrawBelowMinimumIsRefused() { // scenario 2
        SavingsAccount s = savings("7000");
        assertThrows(InsufficientFundsException.class, () -> s.withdraw(money("6500")));
        assertMoney("7000", s.getBalance());
    }

    @Test
    void withdrawDownToMinimumIsAllowed() throws InsufficientFundsException { // scenario 3
        SavingsAccount s = savings("7000");
        s.withdraw(money("6000"));
        assertMoney("1000", s.getBalance());
    }

    @Test
    void overdraftRulesAreFollowed() throws InsufficientFundsException { // scenarios 4, 5, 6
        CurrentAccount c = current("2000");
        c.withdraw(money("11000"));
        assertMoney("-9000", c.getBalance());
        assertThrows(InsufficientFundsException.class, () -> c.withdraw(money("1500")));
        assertMoney("-9000", c.getBalance());
        c.deposit(money("9500"));
        assertMoney("500", c.getBalance());
    }

    @Test
    void transferMovesMoneyAndIsRecorded() throws InsufficientFundsException { // scenario 7
        SavingsAccount s = savings("10000");
        CurrentAccount c = current("0");
        s.transferTo(c, money("3000"));
        assertMoney("7000", s.getBalance());
        assertMoney("3000", c.getBalance());
        assertLast(s, "TRANSFER_OUT", "3000", "7000");
        assertLast(c, "TRANSFER_IN", "3000", "3000");
    }

    @Test
    void failedTransferChangesNothing() { // scenario 8
        SavingsAccount s = savings("1500");
        CurrentAccount c = current("0");
        assertThrows(InsufficientFundsException.class, () -> s.transferTo(c, money("1000")));
        assertMoney("1500", s.getBalance());
        assertMoney("0", c.getBalance());
        assertEquals(1, s.getHistory().size()); // only the opening deposit
        assertEquals(0, c.getHistory().size());
    }

    @Test
    void zeroAndNegativeDepositsAreRefused() { // scenario 9
        SavingsAccount s = savings("2000");
        assertThrows(IllegalArgumentException.class, () -> s.deposit(money("0")));
        assertThrows(IllegalArgumentException.class, () -> s.deposit(money("-50")));
        assertMoney("2000", s.getBalance());
        assertEquals(1, s.getHistory().size());
    }

    @Test
    void applyInterestAddsFourPercent() { // scenario 10
        SavingsAccount s = savings("10000");
        s.applyInterest();
        assertMoney("10400", s.getBalance());
        assertLast(s, "INTEREST", "400", "10400");
    }
}
