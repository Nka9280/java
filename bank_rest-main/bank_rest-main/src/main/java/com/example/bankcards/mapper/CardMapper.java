package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.util.CryptoUtil;
import com.example.bankcards.util.DateGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {
    
    private final byte[] encryptionKey;
    
    public CardMapper(@Value("${jwt.secret}") String secret) {
        this.encryptionKey = getAesKeyFromSecret(secret);
    }
    
    public CardResponse toResponse(Card card, String plainCardNumber) {
        return new CardResponse(
            card.getId(),
            CryptoUtil.maskCardNumber(plainCardNumber),
            card.getOwnerName(),
            card.getExpiration(),
            card.getStatus(),
            card.getBalance()
        );
    }
    
    public CardResponse toResponseMasked(Card card) {
        try {
            String decryptedNumber = CryptoUtil.decryptAesGcm(card.getCardNumberEncrypted(), encryptionKey);
            return toResponse(card, decryptedNumber);
        } catch (Exception e) {
            // If decryption fails, show generic mask
            return new CardResponse(
                card.getId(),
                "**** **** **** ****",
                card.getOwnerName(),
                card.getExpiration(),
                card.getStatus(),
                card.getBalance()
            );
        }
    }
    
    public Card toEntity(String ownerName, java.math.BigDecimal initialBalance) {
        Card card = new Card();
        card.setOwnerName(ownerName);
        card.setExpiration(DateGenerator.generateExpirationDate());
        card.setStatus(com.example.bankcards.entity.CardStatus.ACTIVE);
        card.setBalance(initialBalance);
        
        // Generate and encrypt card number
        String cardNumber = CardNumberGenerator.generateCardNumber();
        card.setCardNumberEncrypted(CryptoUtil.encryptAesGcm(cardNumber, encryptionKey));
        
        return card;
    }
    
    private byte[] getAesKeyFromSecret(String secret) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            return digest.digest(secret.getBytes());
        } catch (Exception e) {
            // Fallback: pad or truncate to 32 bytes
            byte[] key = new byte[32];
            byte[] secretBytes = secret.getBytes();
            for (int i = 0; i < 32; i++) {
                key[i] = secretBytes[i % secretBytes.length];
            }
            return key;
        }
    }
}
