package com.example.wallet.controller;

import com.example.wallet.model.Transaction;
import com.example.wallet.model.User;
import com.example.wallet.service.TransactionService;
import com.example.wallet.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TransactionService transactionService;
    
    // Get wallet balance
    @GetMapping("/balance/{userId}")
    public ResponseEntity<?> getBalance(@PathVariable Long userId) {
        try {
            User user = userService.getUserById(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("walletBalance", user.getWalletBalance());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // Add money to wallet
    @PostMapping("/add-money")
    public ResponseEntity<?> addMoney(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Double amount = Double.valueOf(request.get("amount").toString());
            
            User user = userService.addMoneyToWallet(userId, amount);
            transactionService.addMoneyTransaction(userId, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Money added successfully");
            response.put("newBalance", user.getWalletBalance());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // Send money to another user
    @PostMapping("/send-money")
    public ResponseEntity<?> sendMoney(@RequestBody Map<String, Object> request) {
        try {
            Long senderId = Long.valueOf(request.get("userId").toString());
            String recipientUsername = request.get("recipientUsername").toString();
            Double amount = Double.valueOf(request.get("amount").toString());
            
            Transaction transaction = transactionService.sendMoney(senderId, recipientUsername, amount);
            
            User sender = userService.getUserById(senderId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Money sent successfully");
            response.put("newBalance", sender.getWalletBalance());
            response.put("transactionId", transaction.getId());
            response.put("referenceNumber", transaction.getReferenceNumber());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // Get all transactions
    @GetMapping("/transactions/{userId}")
    public ResponseEntity<?> getTransactions(@PathVariable Long userId) {
        try {
            List<Transaction> transactions = transactionService.getUserTransactions(userId);
            
            List<Map<String, Object>> formattedTransactions = transactions.stream()
                .map(this::formatTransaction)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(formattedTransactions);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // Get transactions by type (credit/debit)
    @GetMapping("/transactions/{userId}/type/{type}")
    public ResponseEntity<?> getTransactionsByType(@PathVariable Long userId, @PathVariable String type) {
        try {
            List<Transaction> transactions = transactionService.getTransactionsByType(userId, type);
            
            List<Map<String, Object>> formattedTransactions = transactions.stream()
                .map(this::formatTransaction)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(formattedTransactions);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // Helper method to format transaction
    private Map<String, Object> formatTransaction(Transaction t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("type", t.getType());
        map.put("category", t.getCategory());
        map.put("amount", t.getAmount());
        map.put("title", t.getTitle());
        map.put("subtitle", t.getSubtitle());
        map.put("status", t.getStatus());
        map.put("referenceNumber", t.getReferenceNumber());
        map.put("date", t.getTransactionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        map.put("time", t.getTransactionDate().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        if (t.getRecipientUsername() != null) {
            map.put("recipientUsername", t.getRecipientUsername());
        }
        return map;
    }
}