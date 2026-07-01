package model;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String accountNumber;
    
    public User(String username, String passwordHash, String fullName, String email, String accountNumber) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.accountNumber = accountNumber;
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getAccountNumber() { return accountNumber; }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    @Override
    public String toString() {
        return String.format("User: %s (%s) - Account: %s", 
            username, fullName, accountNumber);
    }
}