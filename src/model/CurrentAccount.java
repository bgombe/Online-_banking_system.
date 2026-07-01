package model;

import exceptions.InsufficientFundsException;

public class CurrentAccount extends Account {
    private static final long serialVersionUID = 1L;
    
    private double overdraftLimit;
    private double overdraftInterestRate;
    
    public CurrentAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
        this.overdraftLimit = 1000.0;
        this.overdraftInterestRate = 0.12; // 12% interest on overdraft
    }
    
    @Override
    public double calculateInterest() {
        return 0; // Current accounts typically don't earn interest
    }
    
    @Override
    public String getAccountType() {
        return "Current Account";
    }
    
    public double getOverdraftLimit() {
        return overdraftLimit;
    }
    
    public void setOverdraftLimit(double overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }
    
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > getBalance() + overdraftLimit) {
            throw new InsufficientFundsException(
                "Amount exceeds balance and overdraft limit. Available: $" + 
                (getBalance() + overdraftLimit));
        }
        double before = getBalance();
        double after = before - amount;
        setBalance(after);
        boolean overdraftUsed = amount > before;
        addTransaction(new Transaction("WITHDRAWAL", amount,
            "Withdrawal from current account" +
            (overdraftUsed ? " (Overdraft used)" : "")));
    }
}
