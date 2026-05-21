package atm;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Entry point: runs the ATM in the console.
 * Flow: welcome → PIN login → menu loop → exit.
 */
public class Main {
    public static void main(String[] args) {
        // Demo account — change name, PIN, or balance here for testing
        Account demoAccount = new Account("ACC-1001", "Shreyas Kadam", 1234, 2500.00);
        ATMMachine atm = new ATMMachine(demoAccount);
        Scanner scanner = new Scanner(System.in);

        printWelcome(demoAccount);

        // Step 1: Keep asking for PIN until login succeeds or card is blocked
        while (!atm.isAuthenticated()) {
            if (atm.getRemainingPinAttempts() <= 0) {
                System.out.println("Session ended. Please contact your bank.");
                scanner.close();
                return;
            }
            System.out.print("Enter your 4-digit PIN: ");
            try {
                int pin = scanner.nextInt();
                if (atm.authenticate(pin)) {
                    System.out.println("Authentication successful. Welcome, " + demoAccount.getHolderName() + "!");
                }
            } catch (InputMismatchException e) {
                scanner.nextLine(); // Clear bad input (e.g. letters) from the buffer
                System.out.println("Invalid input. Please enter a numeric PIN.");
            }
        }

        // Step 2: Show menu until user chooses Exit (option 5)
        boolean running = true;
        while (running) {
            printMenu(atm);
            System.out.print("Choose an option: ");
            try {
                int choice = scanner.nextInt();
                switch (choice) {
                    case 1:
                        double balance = atm.checkBalance();
                        System.out.printf("Current balance: $%.2f%n", balance);
                        break;
                    case 2:
                        handleDeposit(scanner, atm);
                        break;
                    case 3:
                        handleWithdraw(scanner, atm);
                        break;
                    case 4:
                        atm.printMiniStatement();
                        break;
                    case 5:
                        atm.logout();
                        System.out.println("Thank you for using our ATM. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Invalid input. Please enter a number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Shows errors like insufficient balance or over daily limit
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }

        scanner.close();
    }

    // Startup banner with account and limit info
    private static void printWelcome(Account account) {
        System.out.println("========================================");
        System.out.println("       ATM Machine Simulation");
        System.out.println("========================================");
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("Daily withdrawal limit: $" + ATMMachine.DAILY_WITHDRAWAL_LIMIT);
        System.out.println("Demo PIN: 1234");
        System.out.println("========================================\n");
    }

    private static void printMenu(ATMMachine atm) {
        System.out.println("--- Main Menu ---");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Mini Statement");
        System.out.printf("5. Exit (Remaining daily withdrawal: $%.2f)%n", atm.getRemainingDailyWithdrawal());
    }

    private static void handleDeposit(Scanner scanner, ATMMachine atm) {
        System.out.print("Enter deposit amount: $");
        double amount = scanner.nextDouble();
        atm.deposit(amount);
    }

    private static void handleWithdraw(Scanner scanner, ATMMachine atm) {
        System.out.printf("Remaining daily limit: $%.2f%n", atm.getRemainingDailyWithdrawal());
        System.out.print("Enter withdrawal amount: $");
        double amount = scanner.nextDouble();
        atm.withdraw(amount);
    }
}
