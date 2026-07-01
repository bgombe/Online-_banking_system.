package service;

import dao.AccountDAO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.User;

public class AuthenticationService {
    private Map<String, User> users;
    private AccountDAO accountDAO;
    private User currentUser;
    
    public AuthenticationService() {
        this.users = new HashMap<>();
        this.accountDAO = new AccountDAO();
        loadUsers();
    }
    
    private void loadUsers() {
        List<User> loadedUsers = accountDAO.loadAllUsers();
        for (User user : loadedUsers) {
            users.put(user.getUsername(), user);
        }
    }
    
    public boolean registerUser(String username, String password, String fullName, 
                               String email, String accountNumber) {
        if (users.containsKey(username)) {
            return false;
        }
        
        String passwordHash = hashPassword(password);
        User user = new User(username, passwordHash, fullName, email, accountNumber);
        users.put(username, user);
        accountDAO.saveUser(user);
        return true;
    }
    
    public boolean authenticate(String username, String password) {
        User user = users.get(username);
        if (user == null) {
            return false;
        }
        
        String passwordHash = hashPassword(password);
        if (user.getPasswordHash().equals(passwordHash)) {
            currentUser = user;
            return true;
        }
        return false;
    }
    
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = users.get(username);
        if (user == null) {
            return false;
        }
        
        String oldHash = hashPassword(oldPassword);
        if (!user.getPasswordHash().equals(oldHash)) {
            return false;
        }
        
        user.setPasswordHash(hashPassword(newPassword));
        accountDAO.updateUser(user);
        return true;
    }
    
    private String hashPassword(String password) {
        // Simple hash for demonstration - in production use BCrypt or similar
        return String.valueOf(password.hashCode());
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void logout() {
        currentUser = null;
    }
    
    public boolean isAuthenticated() {
        return currentUser != null;
    }
}