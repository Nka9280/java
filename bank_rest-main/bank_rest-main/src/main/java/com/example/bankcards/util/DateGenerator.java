package com.example.bankcards.util;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

public class DateGenerator {
    
    /**
     * Generate expiration date 3-5 years from now
     */
    public static YearMonth generateExpirationDate() {
        YearMonth now = YearMonth.now();
        int yearsToAdd = 3 + (int)(Math.random() * 3); // 3-5 years
        return now.plusYears(yearsToAdd);
    }
    
    /**
     * Check if card is expired
     */
    public static boolean isExpired(YearMonth expirationDate) {
        return YearMonth.now().isAfter(expirationDate);
    }
    
    /**
     * Get months until expiration
     */
    public static long getMonthsUntilExpiration(YearMonth expirationDate) {
        return ChronoUnit.MONTHS.between(YearMonth.now(), expirationDate);
    }
}
