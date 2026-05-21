package atm;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;

public class Account {
    private static final int MAX_STATEMENT_ENTRIES = 10;

    private final String accountNumber;
    private final String holderName;
    private final int pin;
    private double balance;
    private final Deque<Transaction> transactions = new ArrayDeque<>();

    private LocalDate lastWithdrawalDate;
    private double dailyWithdrawn;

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

    public boolean validatePin(int enteredPin) {
        return pin == enteredPin;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        balance += amount;
        addTransaction(new Transaction(Transaction.Type.DEPOSIT, amount, balance));
    }

    public void withdraw(double amount, double dailyLimit) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        resetDailyLimitIfNewDay();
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

    public void recordBalanceInquiry() {
        addTransaction(new Transaction(Transaction.Type.BALANCE_INQUIRY, 0, balance));
    }

    public double getDailyWithdrawn() {
        resetDailyLimitIfNewDay();
        return dailyWithdrawn;
    }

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

    private void resetDailyLimitIfNewDay() {
        LocalDate today = LocalDate.now();
        if (lastWithdrawalDate == null || !lastWithdrawalDate.equals(today)) {
            dailyWithdrawn = 0;
            lastWithdrawalDate = today;
        }
    }

    private void addTransaction(Transaction transaction) {
        transactions.addLast(transaction);
        while (transactions.size() > MAX_STATEMENT_ENTRIES) {
            transactions.removeFirst();
        }
    }
}
