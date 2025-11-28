package com.example.wallet.service;

import com.example.wallet.model.Transaction;
import com.example.wallet.model.User;
import com.example.wallet.repository.TransactionRepository;
import com.example.wallet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Send money to another user
    @Transactional
    public Transaction sendMoney(Long senderId, String recipientUsername, Double amount) {
        if (amount <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }
        
        // Get sender
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        
        // Get recipient by username
        User recipient = userRepository.findByUsername(recipientUsername);
        if (recipient == null) {
            throw new RuntimeException("Recipient not found");
        }
        
        if (sender.getId().equals(recipient.getId())) {
            throw new RuntimeException("Cannot send money to yourself");
        }
        
        // Check sender balance
        if (sender.getWalletBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        
        // Deduct from sender
        sender.setWalletBalance(sender.getWalletBalance() - amount);
        userRepository.save(sender);
        
        // Add to recipient
        recipient.setWalletBalance(recipient.getWalletBalance() + amount);
        userRepository.save(recipient);
        
        // Create transaction for sender (debit)
        Transaction senderTransaction = new Transaction();
        senderTransaction.setUserId(sender.getId());
        senderTransaction.setType("debit");
        senderTransaction.setCategory("money_sent");
        senderTransaction.setAmount(amount);
        senderTransaction.setTitle("Money Sent");
        senderTransaction.setSubtitle("To " + recipient.getName());
        senderTransaction.setStatus("success");
        senderTransaction.setRecipientUserId(recipient.getId());
        senderTransaction.setRecipientUsername(recipient.getUsername());
        transactionRepository.save(senderTransaction);
        
        // Create transaction for recipient (credit)
        Transaction recipientTransaction = new Transaction();
        recipientTransaction.setUserId(recipient.getId());
        recipientTransaction.setType("credit");
        recipientTransaction.setCategory("money_received");
        recipientTransaction.setAmount(amount);
        recipientTransaction.setTitle("Money Received");
        recipientTransaction.setSubtitle("From " + sender.getName());
        recipientTransaction.setStatus("success");
        recipientTransaction.setRecipientUserId(sender.getId());
        recipientTransaction.setRecipientUsername(sender.getUsername());
        transactionRepository.save(recipientTransaction);
        
        return senderTransaction;
    }
    
    // Add money transaction
    public Transaction addMoneyTransaction(Long userId, Double amount) {
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setType("credit");
        transaction.setCategory("money_added");
        transaction.setAmount(amount);
        transaction.setTitle("Money Added");
        transaction.setSubtitle("Added to wallet");
        transaction.setStatus("success");
        return transactionRepository.save(transaction);
    }
    
    // Get all transactions for user
    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
    }
    
    // Get transactions by type
    public List<Transaction> getTransactionsByType(Long userId, String type) {
        return transactionRepository.findByUserIdAndTypeOrderByTransactionDateDesc(userId, type);
    }
    
    // Get transactions by category
    public List<Transaction> getTransactionsByCategory(Long userId, String category) {
        return transactionRepository.findByUserIdAndCategoryOrderByTransactionDateDesc(userId, category);
    }
}