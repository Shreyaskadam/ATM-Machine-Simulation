package atm;

import java.util.Deque;

public class ATMMachine {
    public static final double DAILY_WITHDRAWAL_LIMIT = 5000.00;
    private static final int MAX_PIN_ATTEMPTS = 3;
    private static final int MINI_STATEMENT_COUNT = 5;

    private final Account account;
    private boolean authenticated;
    private int pinAttempts;

    public ATMMachine(Account account) {
        this.account = account;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public int getRemainingPinAttempts() {
        return MAX_PIN_ATTEMPTS - pinAttempts;
    }

    public boolean authenticate(int pin) {
        if (pinAttempts >= MAX_PIN_ATTEMPTS) {
            System.out.println("Card blocked. Too many incorrect PIN attempts.");
            return false;
        }
        if (account.validatePin(pin)) {
            authenticated = true;
            pinAttempts = 0;
            return true;
        }
        pinAttempts++;
        int remaining = MAX_PIN_ATTEMPTS - pinAttempts;
        if (remaining == 0) {
            System.out.println("Card blocked. Too many incorrect PIN attempts.");
        } else {
            System.out.printf("Incorrect PIN. %d attempt(s) remaining.%n", remaining);
        }
        return false;
    }

    public void logout() {
        authenticated = false;
    }

    public double checkBalance() {
        requireAuth();
        account.recordBalanceInquiry();
        return account.getBalance();
    }

    public void deposit(double amount) {
        requireAuth();
        account.deposit(amount);
        System.out.printf("Deposited $%.2f successfully.%n", amount);
        System.out.printf("New balance: $%.2f%n", account.getBalance());
    }

    public void withdraw(double amount) {
        requireAuth();
        account.withdraw(amount, DAILY_WITHDRAWAL_LIMIT);
        System.out.printf("Withdrawn $%.2f successfully.%n", amount);
        System.out.printf("New balance: $%.2f%n", account.getBalance());
        double usedToday = account.getDailyWithdrawn();
        System.out.printf("Daily withdrawal used: $%.2f / $%.2f%n", usedToday, DAILY_WITHDRAWAL_LIMIT);
    }

    public void printMiniStatement() {
        requireAuth();
        Deque<Transaction> recent = account.getRecentTransactions(MINI_STATEMENT_COUNT);
        System.out.println("\n--- Mini Statement ---");
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("Holder:  " + account.getHolderName());
        System.out.printf("Balance: $%.2f%n%n", account.getBalance());
        if (recent.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : recent) {
                System.out.println(t);
            }
        }
        System.out.println("----------------------\n");
    }

    public Account getAccount() {
        return account;
    }

    public double getDailyWithdrawalLimit() {
        return DAILY_WITHDRAWAL_LIMIT;
    }

    public double getRemainingDailyWithdrawal() {
        return DAILY_WITHDRAWAL_LIMIT - account.getDailyWithdrawn();
    }

    private void requireAuth() {
        if (!authenticated) {
            throw new IllegalStateException("Please authenticate with your PIN first.");
        }
    }
}
