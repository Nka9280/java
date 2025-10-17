package com.example.bankcards.dto.response;

import com.example.bankcards.entity.CardStatus;

import java.math.BigDecimal;
import java.time.YearMonth;

public class CardResponse {
    
    private Long id;
    private String maskedNumber;
    private String ownerName;
    private YearMonth expiration;
    private CardStatus status;
    private BigDecimal balance;
    
    // Constructors
    public CardResponse() {}
    
    public CardResponse(Long id, String maskedNumber, String ownerName, 
                       YearMonth expiration, CardStatus status, BigDecimal balance) {
        this.id = id;
        this.maskedNumber = maskedNumber;
        this.ownerName = ownerName;
        this.expiration = expiration;
        this.status = status;
        this.balance = balance;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getMaskedNumber() { return maskedNumber; }
    public void setMaskedNumber(String maskedNumber) { this.maskedNumber = maskedNumber; }
    
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    
    public YearMonth getExpiration() { return expiration; }
    public void setExpiration(YearMonth expiration) { this.expiration = expiration; }
    
    public CardStatus getStatus() { return status; }
    public void setStatus(CardStatus status) { this.status = status; }
    
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
