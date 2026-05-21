package atm;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Represents a bank account: balance, PIN, and transaction history.
 * Also tracks how much was withdrawn today (for the daily limit).
 */
public class Account {
    // Keep at most this many old transactions in memory
    private static final int MAX_STATEMENT_ENTRIES = 10;

    private final String accountNumber;
    private final String holderName;
    private final int pin;              // Secret PIN (demo only — not secure for real apps)
    private double balance;
    private final Deque<Transaction> transactions = new ArrayDeque<>();

    // Daily withdrawal tracking — resets when the calendar day changes
    private LocalDate lastWithdrawalDate;
    private double dailyWithdrawn;      // Total withdrawn today

    public Account(String accountNumber, String holderName, int pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    // Returns true only if the entered PIN matches the account PIN
    public boolean validatePin(int enteredPin) {
        return pin == enteredPin;
    }

    public double getBalance() {
        return balance;
    }

    // Add money to the account and save a deposit record
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        balance += amount;
        addTransaction(new Transaction(Transaction.Type.DEPOSIT, amount, balance));
    }

    // Take money out if balance and daily limit allow it
    public void withdraw(double amount, double dailyLimit) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        resetDailyLimitIfNewDay();
        // Block withdrawal if it would go over today's limit
        if (dailyWithdrawn + amount > dailyLimit) {
            double remaining = dailyLimit - dailyWithdrawn;
            throw new IllegalArgumentException(
                    String.format("Daily withdrawal limit exceeded. Remaining today: $%.2f", remaining));
        }
        balance -= amount;
        dailyWithdrawn += amount;
        lastWithdrawalDate = LocalDate.now();
        addTransaction(new Transaction(Transaction.Type.WITHDRAW, amount, balance));
    }

    // Log a balance check so it can appear on the mini statement
    public void recordBalanceInquiry() {
        addTransaction(new Transaction(Transaction.Type.BALANCE_INQUIRY, 0, balance));
    }

    public double getDailyWithdrawn() {
        resetDailyLimitIfNewDay();
        return dailyWithdrawn;
    }

    // Returns the last 'count' transactions (newest ones)
    public Deque<Transaction> getRecentTransactions(int count) {
        int limit = Math.min(count, transactions.size());
        Deque<Transaction> recent = new ArrayDeque<>();
        int skipped = transactions.size() - limit;
        int index = 0;
        for (Transaction t : transactions) {
            if (index >= skipped) {
                recent.addLast(t);
            }
            index++;
        }
        return recent;
    }

    // If it's a new day, reset today's withdrawn total to zero
    private void resetDailyLimitIfNewDay() {
        LocalDate today = LocalDate.now();
        if (lastWithdrawalDate == null || !lastWithdrawalDate.equals(today)) {
            dailyWithdrawn = 0;
            lastWithdrawalDate = today;
        }
    }

    // Add new transaction and drop oldest if we have too many stored
    private void addTransaction(Transaction transaction) {
        transactions.addLast(transaction);
        while (transactions.size() > MAX_STATEMENT_ENTRIES) {
            transactions.removeFirst();
        }
    }
}
