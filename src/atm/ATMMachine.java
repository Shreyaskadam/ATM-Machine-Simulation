package atm;

import java.util.Deque;

/**
 * The ATM itself: checks PIN, then runs balance, deposit, withdraw, and mini statement.
 * User must log in with PIN before any banking action.
 */
public class ATMMachine {
    // Maximum money that can be withdrawn in one day
    public static final double DAILY_WITHDRAWAL_LIMIT = 5000.00;
    // Wrong PIN this many times blocks the card for this session
    private static final int MAX_PIN_ATTEMPTS = 3;
    // How many recent transactions to show on mini statement
    private static final int MINI_STATEMENT_COUNT = 5;

    private final Account account;
    private boolean authenticated;  // true after correct PIN
    private int pinAttempts;          // Count of wrong PIN tries

    public ATMMachine(Account account) {
        this.account = account;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public int getRemainingPinAttempts() {
        return MAX_PIN_ATTEMPTS - pinAttempts;
    }

    /**
     * Checks the PIN. On success, user can use the menu.
     * On failure, attempts increase; card blocks after 3 wrong tries.
     */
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

    // End session — user must enter PIN again next time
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

    // Prints account info and the last few transactions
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

    // How much more the user can still withdraw today
    public double getRemainingDailyWithdrawal() {
        return DAILY_WITHDRAWAL_LIMIT - account.getDailyWithdrawn();
    }

    // Every banking action needs a valid PIN login first
    private void requireAuth() {
        if (!authenticated) {
            throw new IllegalStateException("Please authenticate with your PIN first.");
        }
    }
}
