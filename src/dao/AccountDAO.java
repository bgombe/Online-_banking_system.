package dao;

import model.Account;
import model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    private static final String ACCOUNT_FILE = "data/accounts.txt";
    private static final String USER_FILE = "data/users.txt";
    
    public void saveAccount(Account account) {
        List<Account> accounts = loadAllAccounts();
        // Remove existing account if present
        accounts.removeIf(a -> a.getAccountNumber().equals(account.getAccountNumber()));
        accounts.add(account);
        saveAllAccounts(accounts);
    }
    
    public void updateAccount(Account account) {
        saveAccount(account);
    }
    
    public List<Account> loadAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ACCOUNT_FILE))) {
            accounts = (List<Account>) ois.readObject();
        } catch (FileNotFoundException e) {
            // First time running, create file
            saveAllAccounts(accounts);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading accounts: " + e.getMessage());
        }
        return accounts;
    }
    
    private void saveAllAccounts(List<Account> accounts) {
        createDataFolder();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ACCOUNT_FILE))) {
            oos.writeObject(accounts);
        } catch (IOException e) {
            System.err.println("Error saving accounts: " + e.getMessage());
        }
    }
    
    public void saveUser(User user) {
        List<User> users = loadAllUsers();
        users.removeIf(u -> u.getUsername().equals(user.getUsername()));
        users.add(user);
        saveAllUsers(users);
    }
    
    public void updateUser(User user) {
        saveUser(user);
    }
    
    public List<User> loadAllUsers() {
        List<User> users = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            users = (List<User>) ois.readObject();
        } catch (FileNotFoundException e) {
            saveAllUsers(users);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }
    
    private void saveAllUsers(List<User> users) {
        createDataFolder();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    private void createDataFolder() {
        File folder = new File("data");
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }
}
