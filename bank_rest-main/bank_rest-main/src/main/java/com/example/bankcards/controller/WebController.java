package com.example.bankcards.controller;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import com.example.bankcards.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
public class WebController {

    private static final Logger logger = LoggerFactory.getLogger(WebController.class);
    
    private final CardService cardService;
    private final TransferService transferService;
    private final UserService userService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public WebController(CardService cardService, TransferService transferService, UserService userService,
                        org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.cardService = cardService;
        this.transferService = transferService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registration", new com.example.bankcards.dto.RegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registration") com.example.bankcards.dto.RegistrationDto registration,
                               org.springframework.validation.BindingResult bindingResult,
                               Model model) {
        try {
            logger.info("Attempting to register user: {}", registration.getUsername());
            
            // Check validation errors
            if (bindingResult.hasErrors()) {
                logger.warn("Registration validation failed for user: {}", registration.getUsername());
                return "register";
            }
            
            // Validate passwords match
            if (!registration.getPassword().equals(registration.getConfirmPassword())) {
                logger.warn("Password mismatch for user: {}", registration.getUsername());
                model.addAttribute("error", "Passwords do not match");
                return "register";
            }
            
            // Check if user already exists
            if (userService.findByUsername(registration.getUsername()).isPresent()) {
                logger.warn("Username already exists: {}", registration.getUsername());
                model.addAttribute("error", "Username already exists");
                return "register";
            }
            
            // Create new user
            com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
            user.setUsername(registration.getUsername());
            user.setPasswordHash(passwordEncoder.encode(registration.getPassword()));
            
            // Set role based on username
            if ("admin".equalsIgnoreCase(registration.getUsername())) {
                user.setRole(com.example.bankcards.entity.UserRole.ADMIN);
                logger.info("Creating admin user: {}", registration.getUsername());
            } else {
                user.setRole(com.example.bankcards.entity.UserRole.USER);
                logger.info("Creating regular user: {}", registration.getUsername());
            }
            
            user.setEnabled(true);
            
            userService.save(user);
            logger.info("User registered successfully: {}", registration.getUsername());
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            logger.error("Registration failed for user: {}", registration.getUsername(), e);
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        
        logger.info("User {} accessing dashboard, isAdmin: {}", username, isAdmin);
        
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", isAdmin);
        
        if (isAdmin) {
            return "admin-dashboard";
        } else {
            return "user-dashboard";
        }
    }

    @GetMapping("/cards")
    public String cards(@AuthenticationPrincipal UserDetails userDetails, 
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String search,
                       Model model) {
        String username = userDetails.getUsername();
        Page<com.example.bankcards.dto.CardDtos.CardResponse> cards;
        
        if (search != null && !search.trim().isEmpty()) {
            cards = cardService.searchOwn(username, search, PageRequest.of(page, size));
            model.addAttribute("search", search);
        } else {
            cards = cardService.listOwn(username, PageRequest.of(page, size));
        }
        
        model.addAttribute("cards", cards);
        model.addAttribute("username", username);
        return "cards";
    }

    @GetMapping("/cards/new")
    public String newCardForm(Model model) {
        model.addAttribute("card", new CardForm());
        return "card-form";
    }

    @PostMapping("/cards")
    public String createCard(@AuthenticationPrincipal UserDetails userDetails,
                           @ModelAttribute CardForm cardForm) {
        String username = userDetails.getUsername();
        logger.info("User {} creating new card", username);
        
        try {
            com.example.bankcards.dto.CardDtos.CreateCardRequest request = 
                    new com.example.bankcards.dto.CardDtos.CreateCardRequest();
            // Auto-generate card number and expiration
            request.cardNumber = com.example.bankcards.util.CardNumberGenerator.generateCardNumber();
            request.ownerName = cardForm.getOwnerName();
            request.expiration = com.example.bankcards.util.DateGenerator.generateExpirationDate();
            request.initialBalance = cardForm.getInitialBalance();
            
            cardService.createForUser(username, request);
            logger.info("Card created successfully for user: {}", username);
            return "redirect:/cards";
        } catch (Exception e) {
            logger.error("Failed to create card for user: {}", username, e);
            return "redirect:/cards?error=creation_failed";
        }
    }

    @GetMapping("/transfers")
    public String transfers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        Page<com.example.bankcards.dto.CardDtos.CardResponse> ownCards = 
                cardService.listOwn(username, PageRequest.of(0, 100));
        
        model.addAttribute("ownCards", ownCards.getContent());
        model.addAttribute("transfer", new TransferForm());
        return "transfers";
    }

    @PostMapping("/transfers")
    public String createTransfer(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute TransferForm transferForm) {
        String username = userDetails.getUsername();
        logger.info("User {} creating transfer from card {} to card {}, amount: {}", 
                   username, transferForm.getFromCardId(), transferForm.getToCardId(), transferForm.getAmount());
        
        try {
            com.example.bankcards.dto.TransferDtos.CreateTransferRequest request = 
                    new com.example.bankcards.dto.TransferDtos.CreateTransferRequest();
            request.fromCardId = transferForm.getFromCardId();
            request.toCardId = transferForm.getToCardId();
            request.amount = transferForm.getAmount();
            
            transferService.transferOwn(username, request);
            logger.info("Transfer between own cards completed for user: {}", username);
            
            return "redirect:/cards";
        } catch (Exception e) {
            logger.error("Transfer failed for user: {}", username, e);
            return "redirect:/transfers?error=transfer_failed";
        }
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        // Get all users for admin management
        var users = userService.findAll();
        model.addAttribute("users", users);
        return "admin-dashboard"; // Use existing template
    }

    @GetMapping("/admin/cards")
    public String adminCards(Model model) {
        // Get all cards for admin management
        Page<com.example.bankcards.dto.CardDtos.CardResponse> allCards = 
                cardService.listAll(PageRequest.of(0, 100));
        model.addAttribute("cards", allCards.getContent());
        return "admin-dashboard"; // Use existing template
    }

    @GetMapping("/admin/stats")
    public String adminStats(Model model) {
        // Get statistics for admin dashboard
        var users = userService.findAll();
        Page<com.example.bankcards.dto.CardDtos.CardResponse> allCards = 
                cardService.listAll(PageRequest.of(0, 100));
        
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalCards", allCards.getTotalElements());
        model.addAttribute("activeCards", allCards.getContent().stream()
                .filter(card -> "ACTIVE".equals(card.status.toString()))
                .count());
        
        return "admin-dashboard";
    }

    @GetMapping("/admin/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new UserForm());
        return "user-form";
    }

    @PostMapping("/admin/users")
    public String createUser(@Valid @ModelAttribute("user") UserForm userForm,
                           org.springframework.validation.BindingResult bindingResult,
                           Model model) {
        try {
            if (bindingResult.hasErrors()) {
                return "user-form";
            }
            
            // Check if user already exists
            if (userService.findByUsername(userForm.getUsername()).isPresent()) {
                model.addAttribute("error", "Username already exists");
                return "user-form";
            }
            
            // Create new user
            com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
            user.setUsername(userForm.getUsername());
            user.setPasswordHash(passwordEncoder.encode(userForm.getPassword()));
            user.setRole(userForm.getRole());
            user.setEnabled(userForm.isEnabled());
            
            userService.save(user);
            logger.info("Admin created new user: {}", userForm.getUsername());
            return "redirect:/admin/users";
        } catch (Exception e) {
            logger.error("Failed to create user: {}", userForm.getUsername(), e);
            model.addAttribute("error", "Failed to create user: " + e.getMessage());
            return "user-form";
        }
    }

    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            logger.info("Admin deleted user with ID: {}", id);
            return "redirect:/admin/users";
        } catch (Exception e) {
            logger.error("Failed to delete user with ID: {}", id, e);
            return "redirect:/admin/users?error=delete_failed";
        }
    }

    @PostMapping("/admin/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id) {
        try {
            var user = userService.findById(id);
            if (user.isPresent()) {
                var userEntity = user.get();
                userEntity.setEnabled(!userEntity.isEnabled());
                userService.save(userEntity);
                logger.info("Admin toggled status for user: {}", userEntity.getUsername());
            }
            return "redirect:/admin/users";
        } catch (Exception e) {
            logger.error("Failed to toggle status for user with ID: {}", id, e);
            return "redirect:/admin/users?error=toggle_failed";
        }
    }

    @GetMapping("/admin/cards/new")
    public String newCardFormAdmin(Model model) {
        model.addAttribute("card", new CardForm());
        model.addAttribute("users", userService.findAll());
        return "admin-card-form";
    }

    @PostMapping("/admin/cards")
    public String createCardAdmin(@ModelAttribute CardForm cardForm,
                                @RequestParam Long userId) {
        try {
            var user = userService.findById(userId);
            if (user.isEmpty()) {
                return "redirect:/admin/cards?error=user_not_found";
            }
            
            String username = user.get().getUsername();
            com.example.bankcards.dto.CardDtos.CreateCardRequest request = 
                    new com.example.bankcards.dto.CardDtos.CreateCardRequest();
            request.cardNumber = com.example.bankcards.util.CardNumberGenerator.generateCardNumber();
            request.ownerName = cardForm.getOwnerName();
            request.expiration = com.example.bankcards.util.DateGenerator.generateExpirationDate();
            request.initialBalance = cardForm.getInitialBalance();
            
            cardService.createForUser(username, request);
            logger.info("Admin created card for user: {}", username);
            return "redirect:/admin/cards";
        } catch (Exception e) {
            logger.error("Failed to create card for user ID: {}", userId, e);
            return "redirect:/admin/cards?error=creation_failed";
        }
    }

    @PostMapping("/admin/cards/{id}/delete")
    public String deleteCardAdmin(@PathVariable Long id) {
        try {
            cardService.deleteAdmin(id);
            logger.info("Admin deleted card with ID: {}", id);
            return "redirect:/admin/cards";
        } catch (Exception e) {
            logger.error("Failed to delete card with ID: {}", id, e);
            return "redirect:/admin/cards?error=delete_failed";
        }
    }

    @PostMapping("/admin/cards/{id}/status")
    public String updateCardStatusAdmin(@PathVariable Long id,
                                      @RequestParam String status) {
        try {
            com.example.bankcards.entity.CardStatus cardStatus = 
                    com.example.bankcards.entity.CardStatus.valueOf(status.toUpperCase());
            cardService.updateStatusAdmin(id, cardStatus);
            logger.info("Admin updated card {} status to {}", id, status);
            return "redirect:/admin/cards";
        } catch (Exception e) {
            logger.error("Failed to update card {} status to {}", id, status, e);
            return "redirect:/admin/cards?error=update_failed";
        }
    }

    // Form classes
    public static class CardForm {
        private String cardNumber;
        private String ownerName;
        private java.time.YearMonth expiration;
        private BigDecimal initialBalance = BigDecimal.ZERO;

        // Getters and setters
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
        public String getOwnerName() { return ownerName; }
        public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
        public java.time.YearMonth getExpiration() { return expiration; }
        public void setExpiration(java.time.YearMonth expiration) { this.expiration = expiration; }
        public BigDecimal getInitialBalance() { return initialBalance; }
        public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }
    }

    public static class TransferForm {
        private Long fromCardId;
        private Long toCardId;
        private BigDecimal amount;

        // Getters and setters
        public Long getFromCardId() { return fromCardId; }
        public void setFromCardId(Long fromCardId) { this.fromCardId = fromCardId; }
        public Long getToCardId() { return toCardId; }
        public void setToCardId(Long toCardId) { this.toCardId = toCardId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    public static class UserForm {
        private String username;
        private String password;
        private com.example.bankcards.entity.UserRole role = com.example.bankcards.entity.UserRole.USER;
        private boolean enabled = true;

        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public com.example.bankcards.entity.UserRole getRole() { return role; }
        public void setRole(com.example.bankcards.entity.UserRole role) { this.role = role; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
