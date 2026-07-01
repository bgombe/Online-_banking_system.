package ui;

import model.Account;
import model.Transaction;
import model.User;
import service.BankingService;
import service.AuthenticationService;
import service.TransactionService;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;

import java.util.List;
import java.util.Scanner;

public class BankingUI {
    private BankingService bankingService;
    private AuthenticationService authService;
    private TransactionService transactionService;
    private Scanner scanner;
    private User currentUser;
    
    public BankingUI() {
        this.bankingService = new BankingService();
        this.authService = new AuthenticationService();
        this.transactionService = new TransactionService();
        this.scanner = new Scanner(System.in);
        this.currentUser = null;
    }
    
    public void start() {
        System.out.println("==========================================");
        System.out.println("   WELCOME TO ONLINE BANKING SYSTEM      ");
        System.out.println("==========================================");
        
        while (true) {
            if (!authService.isAuthenticated()) {
                showLoginMenu();
            } else {
                currentUser = authService.getCurrentUser();
                showMainMenu();
            }
        }
    }
    
    private void showLoginMenu() {
        System.out.println("\n--- LOGIN / REGISTER ---");
        System.out.println("1. Login");
        System.out.println("2. Register New User");
        System.out.println("3. Exit");
        System.out.print("Choose option: ");
        
        int choice = getIntInput();
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                System.out.println("Thank you for using Online Banking System!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }
    
    private void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        if (authService.authenticate(username, password)) {
            currentUser = authService.getCurrentUser();
            System.out.println("\n✅ Login successful! Welcome, " + currentUser.getFullName());
        } else {
            System.out.println("❌ Invalid username or password. Please try again.");
        }
    }
    
    private void register() {
        System.out.println("\n--- REGISTER NEW USER ---");
        System.out.print("Choose account type (SAVINGS/CURRENT): ");
        String accountType = scanner.nextLine().toUpperCase();
        
        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine();
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter initial deposit: $");
        double initialDeposit = getDoubleInput();
        
        // Generate account number
        String accountNumber = generateAccountNumber();
        
        try {
            Account account = bankingService.createAccount(accountType, accountNumber, fullName, initialDeposit);
            if (authService.registerUser(username, password, fullName, email, accountNumber)) {
                System.out.println("\n✅ Registration successful!");
                System.out.println("Your account number is: " + accountNumber);
                System.out.println("Account Type: " + account.getAccountType());
                System.out.println("Initial Balance: $" + initialDeposit);
            } else {
                System.out.println("❌ Username already exists. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }
    
    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
    
    private void showMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Transfer Money");
        System.out.println("5. View Transaction History");
        System.out.println("6. Account Details");
        System.out.println("7. Export Transactions");
        System.out.println("8. Close Account");
        System.out.println("9. Logout");
        System.out.print("Choose option: ");
        
        int choice = getIntInput();
        try {
            switch (choice) {
                case 1:
                    checkBalance();
                    break;
                case 2:
                    deposit();
                    break;
                case 3:
                    withdraw();
                    break;
                case 4:
                    transfer();
                    break;
                case 5:
                    viewTransactionHistory();
                    break;
                case 6:
                    viewAccountDetails();
                    break;
                case 7:
                    exportTransactions();
                    break;
                case 8:
                    closeAccount();
                    break;
                case 9:
                    logout();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        } catch (AccountNotFoundException e) {
            System.out.println("❌ Error: " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("❌ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ An error occurred: " + e.getMessage());
        }
    }
    
    private void checkBalance() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        double balance = bankingService.checkBalance(accountNumber);
        Account account = bankingService.getAccount(accountNumber);
        System.out.printf("\n💰 Account Balance: $%.2f\n", balance);
        System.out.println("Account Type: " + account.getAccountType());
    }
    
    private void deposit() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        System.out.print("Enter amount to deposit: $");
        double amount = getDoubleInput();
        
        bankingService.deposit(accountNumber, amount);
        double newBalance = bankingService.checkBalance(accountNumber);
        System.out.printf("\n✅ Deposit successful! New balance: $%.2f\n", newBalance);
    }
    
    private void withdraw() throws AccountNotFoundException, InsufficientFundsException {
        String accountNumber = getAccountNumber();
        System.out.print("Enter amount to withdraw: $");
        double amount = getDoubleInput();
        
        bankingService.withdraw(accountNumber, amount);
        double newBalance = bankingService.checkBalance(accountNumber);
        System.out.printf("\n✅ Withdrawal successful! New balance: $%.2f\n", newBalance);
    }
    
    private void transfer() throws AccountNotFoundException, InsufficientFundsException {
        System.out.print("Enter source account number: ");
        String fromAccount = scanner.nextLine();
        System.out.print("Enter destination account number: ");
        String toAccount = scanner.nextLine();
        System.out.print("Enter amount to transfer: $");
        double amount = getDoubleInput();
        
        bankingService.transfer(fromAccount, toAccount, amount);
        double newBalance = bankingService.checkBalance(fromAccount);
        System.out.printf("\n✅ Transfer successful! New balance: $%.2f\n", newBalance);
    }
    
    private void viewTransactionHistory() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        List<Transaction> transactions = bankingService.getTransactionHistory(accountNumber);
        
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            System.out.printf("%-15s %-15s %-12s %-20s %s\n", 
                "Transaction ID", "Type", "Amount", "Timestamp", "Description");
            System.out.println("=".repeat(80));
            for (Transaction t : transactions) {
                System.out.printf("%-15s %-15s $%-11.2f %-20s %s\n",
                    t.getTransactionId(), t.getType(), t.getAmount(),
                    t.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    t.getDescription());
            }
        }
    }
    
    private void viewAccountDetails() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        Account account = bankingService.getAccount(accountNumber);
        System.out.println("\n--- ACCOUNT DETAILS ---");
        System.out.println(account);
        System.out.println("Number of Transactions: " + account.getTransactions().size());
    }
    
    private void exportTransactions() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        List<Transaction> transactions = bankingService.getTransactionHistory(accountNumber);
        
        System.out.print("Export format (CSV/TEXT): ");
        String format = scanner.nextLine().toUpperCase();
        if (!format.equals("CSV") && !format.equals("TEXT")) {
            System.out.println("Invalid format. Using TEXT as default.");
            format = "TEXT";
        }
        
        transactionService.exportTransactions(accountNumber, transactions, format);
    }
    
    private void closeAccount() throws AccountNotFoundException {
        String accountNumber = getAccountNumber();
        Account account = bankingService.getAccount(accountNumber);
        System.out.println("\n--- CLOSE ACCOUNT ---");
        System.out.println("Account Details:");
        System.out.println(account);
        System.out.print("Are you sure you want to close this account? (Y/N): ");
        String confirm = scanner.nextLine().toUpperCase();
        
        if (confirm.equals("Y")) {
            bankingService.closeAccount(accountNumber);
            System.out.println("✅ Account closed successfully.");
        } else {
            System.out.println("Account closure cancelled.");
        }
    }
    
    private void logout() {
        authService.logout();
        currentUser = null;
        System.out.println("✅ Logged out successfully.");
    }
    
    private String getAccountNumber() {
        System.out.print("Enter account number: ");
        return scanner.nextLine();
    }
    
    private int getIntInput() {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
    
    private double getDoubleInput() {
        while (true) {
            try {
                double value = Double.parseDouble(scanner.nextLine());
                if (value < 0) {
                    System.out.print("Amount cannot be negative. Please enter a positive number: ");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid amount: ");
            }
        }
    }
    
    public static void main(String[] args) {
        BankingUI ui = new BankingUI();
        ui.start();
    }
}