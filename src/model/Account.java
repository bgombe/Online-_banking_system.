package model;

import exceptions.InsufficientFundsException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    protected void setBalance(double balance) {
        this.balance = balance;
    }
    
    private String accountNumber;
    private String accountHolderName;
    private double balance;
    private List<Transaction> transactions;
    private boolean isActive;
    
    public Account(String accountNumber, String accountHolderName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
        this.isActive = true;
    }
    
    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public boolean isActive() { return isActive; }
    
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    // Business methods
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        this.balance += amount;
        addTransaction(new Transaction("DEPOSIT", amount, "Deposit to account"));
    }
    
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > this.balance) {
            throw new InsufficientFundsException("Insufficient funds. Balance: " + this.balance);
        }
        this.balance -= amount;
        addTransaction(new Transaction("WITHDRAWAL", amount, "Withdrawal from account"));
    }
    
    public void transfer(Account targetAccount, double amount) throws InsufficientFundsException {
        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account cannot be null");
        }
        if (!targetAccount.isActive()) {
            throw new IllegalStateException("Target account is inactive");
        }
        
        this.withdraw(amount);
        targetAccount.deposit(amount);
        addTransaction(new Transaction("TRANSFER_OUT", amount, 
            "Transfer to " + targetAccount.getAccountNumber()));
        targetAccount.addTransaction(new Transaction("TRANSFER_IN", amount, 
            "Transfer from " + this.getAccountNumber()));
    }
    
    protected void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
    
    // Abstract methods for subclasses
    public abstract double calculateInterest();
    public abstract String getAccountType();
    
    @Override
    public String toString() {
        return String.format("Account: %s | Holder: %s | Type: %s | Balance: $%.2f | Status: %s",
            accountNumber, accountHolderName, getAccountType(), balance, 
            isActive ? "Active" : "Inactive");
    }
}