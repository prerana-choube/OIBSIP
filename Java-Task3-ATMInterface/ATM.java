import java.io.Console;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Console interface for login, menu navigation, and input validation.
 */
public class ATM {
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner = new Scanner(System.in);
    private final Console console = System.console();

    public ATM(Bank bank) {
        this.bank = bank;
    }

    public void start() {
        System.out.println("=== ATM Simulation ===");
        if (console == null) {
            System.out.println("Note: Run from a system terminal to hide PIN input while typing.");
        }

        Account currentAccount = login();
        if (currentAccount == null) {
            System.out.println("Access denied. Too many failed attempts.");
            return;
        }

        System.out.println("\nWelcome, " + currentAccount.getUserId() + "!");
        runMenu(currentAccount);
    }

    private Account login() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            System.out.print("User ID: ");
            String userId = scanner.nextLine().trim();

            char[] pin = readPin();
            Account account = bank.authenticate(userId, pin);
            if (account != null) {
                return account;
            }
            System.out.println("Invalid User ID or PIN. Attempts left: " + (MAX_LOGIN_ATTEMPTS - attempt));
        }
        return null;
    }

    private char[] readPin() {
        if (console != null) {
            char[] password = console.readPassword("PIN: ");
            return password == null ? new char[0] : password;
        }
        System.out.print("PIN: ");
        return scanner.nextLine().toCharArray();
    }

    private void runMenu(Account account) {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Menu (Balance: " + account.getBalance().toPlainString() + ") ---");
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showHistory(account);
                case "2" -> handleWithdraw(account);
                case "3" -> handleDeposit(account);
                case "4" -> handleTransfer(account);
                case "5" -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Please choose a valid option (1-5).");
            }
        }
    }

    private void showHistory(Account account) {
        List<Transaction> history = account.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions in this session yet.");
            return;
        }
        System.out.println("--- Transaction History ---");
        for (Transaction tx : history) {
            System.out.println("- " + tx);
        }
    }

    private void handleWithdraw(Account account) {
        BigDecimal amount = readPositiveAmount("Amount to withdraw: ");
        if (amount == null) {
            return;
        }
        if (account.withdraw(amount)) {
            System.out.println("Withdrawal successful. New balance: " + account.getBalance().toPlainString());
        } else {
            System.out.println("Insufficient Funds");
        }
    }

    private void handleDeposit(Account account) {
        BigDecimal amount = readPositiveAmount("Amount to deposit: ");
        if (amount == null) {
            return;
        }
        if (account.deposit(amount)) {
            System.out.println("Deposit successful. New balance: " + account.getBalance().toPlainString());
        } else {
            System.out.println("Invalid amount.");
        }
    }

    private void handleTransfer(Account account) {
        System.out.print("Recipient User ID: ");
        String recipientId = scanner.nextLine().trim();

        BigDecimal amount = readPositiveAmount("Amount to transfer: ");
        if (amount == null) {
            return;
        }

        Bank.TransferResult result = bank.transfer(account, recipientId, amount);
        switch (result) {
            case SUCCESS -> System.out.println(
                    "Transfer successful. New balance: " + account.getBalance().toPlainString());
            case INSUFFICIENT_FUNDS -> System.out.println("Insufficient Funds");
            case SELF_TRANSFER -> System.out.println("You cannot transfer to your own account.");
            case RECIPIENT_NOT_FOUND -> System.out.println("Recipient account not found.");
            case INVALID_AMOUNT -> System.out.println("Please enter an amount greater than 0.");
        }
    }

    private BigDecimal readPositiveAmount(String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(raw);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Amount must be greater than zero.");
                return null;
            }
            return amount;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }
}
