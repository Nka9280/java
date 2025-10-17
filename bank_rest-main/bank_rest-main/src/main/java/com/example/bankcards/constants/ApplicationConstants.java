package com.example.bankcards.constants;

public final class ApplicationConstants {
    
    private ApplicationConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    // Security Constants
    public static final String ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";
    public static final String DEFAULT_USER_PASSWORD = "user123";
    
    // Card Constants
    public static final int CARD_NUMBER_LENGTH = 16;
    public static final String CARD_MASK_PATTERN = "**** **** **** ";
    public static final int CARD_MASK_VISIBLE_DIGITS = 4;
    public static final int MIN_CARD_EXPIRY_YEARS = 3;
    public static final int MAX_CARD_EXPIRY_YEARS = 5;
    
    // Validation Constants
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MIN_PASSWORD_LENGTH = 6;
    
    // Pagination Constants
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int ADMIN_PAGE_SIZE = 100;
    
    // Encryption Constants
    public static final String AES_ALGORITHM = "AES";
    public static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
    public static final int GCM_TAG_LENGTH = 128;
    public static final int IV_LENGTH = 12;
    public static final int AES_KEY_LENGTH = 32;
    
    // URL Constants
    public static final String LOGIN_URL = "/login";
    public static final String REGISTER_URL = "/register";
    public static final String DASHBOARD_URL = "/dashboard";
    public static final String ADMIN_DASHBOARD_URL = "/admin/dashboard";
    public static final String CARDS_URL = "/cards";
    public static final String TRANSFERS_URL = "/transfers";
    
    // Error Messages
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_CARD_NOT_FOUND = "Card not found";
    public static final String ERROR_INSUFFICIENT_FUNDS = "Insufficient funds";
    public static final String ERROR_CARD_NOT_ACTIVE = "Card not active";
    public static final String ERROR_SAME_CARD_TRANSFER = "Cannot transfer to the same card";
    public static final String ERROR_USERNAME_EXISTS = "Username already exists";
    public static final String ERROR_PASSWORDS_DONT_MATCH = "Passwords do not match";
}
