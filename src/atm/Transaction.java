package atm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Stores one ATM activity (deposit, withdraw, or balance check).
 * Used when printing the mini statement.
 */
public class Transaction {
    // How date and time appear on the mini statement
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Three kinds of actions we record
    public enum Type { DEPOSIT, WITHDRAW, BALANCE_INQUIRY }

    private final Type type;
    private final double amount;           // Money moved (0 for balance check)
    private final double balanceAfter;     // Balance right after this action
    private final LocalDateTime timestamp; // When the action happened

    public Transaction(Type type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now(); // Record time when transaction is created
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

    // Builds one readable line for the mini statement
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
