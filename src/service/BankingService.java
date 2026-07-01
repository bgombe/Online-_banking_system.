package service;

import model.Account;
import model.Transaction;
import model.SavingsAccount;
import model.CurrentAccount;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import dao.AccountDAO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class BankingService {
    private Map<String, Account> accounts;
    private AccountDAO accountDAO;
    private ReentrantLock lock;
    
    public BankingService() {
        this.accounts = new ConcurrentHashMap<>();
        this.accountDAO = new AccountDAO();
        this.lock = new ReentrantLock();
        loadAccounts();
    }
    
    private void loadAccounts() {
        List<Account> loadedAccounts = accountDAO.loadAllAccounts();
        for (Account account : loadedAccounts) {
            accounts.put(account.getAccountNumber(), account);
        }
    }
    
    public Account createAccount(String type, String accountNumber, String holderName, double initialBalance) {
        lock.lock();
        try {
            Account account;
            if ("SAVINGS".equalsIgnoreCase(type)) {
                account = new SavingsAccount(accountNumber, holderName, initialBalance);
            } else if ("CURRENT".equalsIgnoreCase(type)) {
                account = new CurrentAccount(accountNumber, holderName, initialBalance);
            } else {
                throw new IllegalArgumentException("Invalid account type: " + type);
            }
            
            accounts.put(accountNumber, account);
            accountDAO.saveAccount(account);
            return account;
        } finally {
            lock.unlock();
        }
    }
    
    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }
    
    public void deposit(String accountNumber, double amount) throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        lock.lock();
        try {
            account.deposit(amount);
            accountDAO.updateAccount(account);
        } finally {
            lock.unlock();
        }
    }
    
    public void withdraw(String accountNumber, double amount) 
            throws AccountNotFoundException, InsufficientFundsException {
        Account account = getAccount(accountNumber);
        lock.lock();
        try {
            account.withdraw(amount);
            accountDAO.updateAccount(account);
        } finally {
            lock.unlock();
        }
    }
    
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount) 
            throws AccountNotFoundException, InsufficientFundsException {
        Account fromAccount = getAccount(fromAccountNumber);
        Account toAccount = getAccount(toAccountNumber);
        
        lock.lock();
        try {
            fromAccount.transfer(toAccount, amount);
            accountDAO.updateAccount(fromAccount);
            accountDAO.updateAccount(toAccount);
        } finally {
            lock.unlock();
        }
    }
    
    public double checkBalance(String accountNumber) throws AccountNotFoundException {
        return getAccount(accountNumber).getBalance();
    }
    
    public List<Transaction> getTransactionHistory(String accountNumber) throws AccountNotFoundException {
        return getAccount(accountNumber).getTransactions();
    }
    
    public void closeAccount(String accountNumber) throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        lock.lock();
        try {
            account.setActive(false);
            accountDAO.updateAccount(account);
        } finally {
            lock.unlock();
        }
    }
    
    public List<Account> getAllAccounts() {
        return List.copyOf(accounts.values());
    }
}