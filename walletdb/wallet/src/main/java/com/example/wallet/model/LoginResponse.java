package com.example.wallet.model;

public class LoginResponse {
    private Long id;
    private String username;
    private String name;
    private String email;
    private String message;
    private Double walletBalance;  // NEW: Add wallet balance
    
    // Constructors
    public LoginResponse() {}
    
    public LoginResponse(User user, String message) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.email = user.getEmail();
        this.walletBalance = user.getWalletBalance();  // NEW
        this.message = message;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    // NEW: Wallet balance getter and setter
    public Double getWalletBalance() {
        return walletBalance;
    }
    
    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }
}