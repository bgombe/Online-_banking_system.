package service;

import model.Transaction;
import model.Account;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class TransactionService {
    private static final String TRANSACTION_FILE = "data/transactions.txt";
    private ReentrantLock lock;
    
    public TransactionService() {
        this.lock = new ReentrantLock();
    }
    
    public void logTransaction(Transaction transaction) {
        lock.lock();
        try (FileWriter fw = new FileWriter(TRANSACTION_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(transaction.toString());
        } catch (IOException e) {
            System.err.println("Error logging transaction: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
    
    public List<String> getTransactionLogs() {
        List<String> logs = new ArrayList<>();
        lock.lock();
        try (BufferedReader br = new BufferedReader(new FileReader(TRANSACTION_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                logs.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading transaction logs: " + e.getMessage());
        } finally {
            lock.unlock();
        }
        return logs;
    }
    
    public void exportTransactions(String accountNumber, List<Transaction> transactions, String format) {
        lock.lock();
        try {
            String filename = "transactions_" + accountNumber + "_" + 
                             LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) 
                             + "." + format.toLowerCase();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter("exports/" + filename))) {
                if ("csv".equalsIgnoreCase(format)) {
                    writer.println("Transaction ID,Type,Amount,Timestamp,Description");
                    for (Transaction t : transactions) {
                        writer.printf("%s,%s,%.2f,%s,%s%n",
                            t.getTransactionId(), t.getType(), t.getAmount(),
                            t.getTimestamp(), t.getDescription());
                    }
                } else {
                    for (Transaction t : transactions) {
                        writer.println(t.toString());
                    }
                }
            }
            System.out.println("Transactions exported to: exports/" + filename);
        } catch (IOException e) {
            System.err.println("Error exporting transactions: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}