package com.example.bankcards.util;

import java.util.Random;

public class CardNumberGenerator {
    
    private static final Random random = new Random();
    
    /**
     * Generates a valid Luhn algorithm card number
     */
    public static String generateCardNumber() {
        // Generate 15 digits (16th will be check digit)
        StringBuilder cardNumber = new StringBuilder();
        
        // Start with common BIN (Bank Identification Number)
        cardNumber.append("4"); // Visa starts with 4
        
        // Generate 14 more digits
        for (int i = 0; i < 14; i++) {
            cardNumber.append(random.nextInt(10));
        }
        
        // Calculate and append check digit using Luhn algorithm
        String baseNumber = cardNumber.toString();
        int checkDigit = calculateLuhnCheckDigit(baseNumber);
        cardNumber.append(checkDigit);
        
        return cardNumber.toString();
    }
    
    /**
     * Calculate Luhn check digit
     */
    private static int calculateLuhnCheckDigit(String number) {
        int sum = 0;
        boolean alternate = false;
        
        // Process digits from right to left
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(number.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (10 - (sum % 10)) % 10;
    }
    
    /**
     * Validate card number using Luhn algorithm
     */
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return sum % 10 == 0;
    }
}
