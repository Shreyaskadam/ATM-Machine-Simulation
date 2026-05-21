package atm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public enum Type { DEPOSIT, WITHDRAW, BALANCE_INQUIRY }

    private final Type type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;

    public Transaction(Type type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
    }

    public Type getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        String time = timestamp.format(FORMATTER);
        switch (type) {
            case DEPOSIT:
                return String.format("[%s] DEPOSIT    +$%.2f  | Balance: $%.2f", time, amount, balanceAfter);
            case WITHDRAW:
                return String.format("[%s] WITHDRAW   -$%.2f  | Balance: $%.2f", time, amount, balanceAfter);
            case BALANCE_INQUIRY:
            default:
                return String.format("[%s] BALANCE CHECK       | Balance: $%.2f", time, balanceAfter);
        }
    }
}
