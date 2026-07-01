package model;

import exceptions.InsufficientFundsException;

public class SavingsAccount extends Account {
    private static final long serialVersionUID = 1L;
    
    private static final double INTEREST_RATE = 0.045; // 4.5% annual interest
    private double minimumBalance;
    
    public SavingsAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
        this.minimumBalance = 500.0; // Minimum balance requirement
    }
    
    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 12; // Monthly interest
    }
    
    @Override
    public String getAccountType() {
        return "Savings Account";
    }
    
    public double getMinimumBalance() {
        return minimumBalance;
    }
    
    public void setMinimumBalance(double minimumBalance) {
        this.minimumBalance = minimumBalance;
    }
    
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > getBalance()) {
            throw new InsufficientFundsException("Insufficient funds. Balance: " + getBalance());
        }
        if (getBalance() - amount < minimumBalance) {
            throw new InsufficientFundsException(
                "Withdrawal would bring balance below minimum of $" + minimumBalance);
        }
        setBalance(getBalance() - amount);
        addTransaction(new model.Transaction("WITHDRAWAL", amount, "Withdrawal from savings account"));
    }
}
