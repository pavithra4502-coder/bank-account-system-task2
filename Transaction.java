package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Transaction(LocalDateTime date, String type, BigDecimal amount, BigDecimal balanceAfter) {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @Override
    public String toString() {
        return String.format("%s  %-12s  %12.2f  %12.2f", date.format(FORMAT), type, amount, balanceAfter);
    }
}
