package com.example.bankcards.service;

import com.example.bankcards.dto.CardDtos.*;
import com.example.bankcards.entity.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CardService {

	private final CardRepository cardRepository;
	private final UserRepository userRepository;
	private final byte[] encryptionKey;

	public CardService(CardRepository cardRepository,
					 UserRepository userRepository,
					 @Value("${jwt.secret}") String secret
	) {
		this.cardRepository = cardRepository;
		this.userRepository = userRepository;
		// Convert JWT secret to proper AES key (32 bytes)
		this.encryptionKey = getAesKeyFromSecret(secret);
	}
	
	private byte[] getAesKeyFromSecret(String secret) {
		// Use SHA-256 to create a 32-byte key from the secret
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

	@Transactional
	public CardResponse createForUser(String username, CreateCardRequest req) {
		User owner = userRepository.findByUsername(username).orElseThrow();
		Card card = new Card();
		card.setOwner(owner);
		card.setOwnerName(req.ownerName);
		card.setExpiration(req.expiration);
		card.setStatus(CardStatus.ACTIVE);
		card.setBalance(req.initialBalance == null ? BigDecimal.ZERO : req.initialBalance);
		card.setCardNumberEncrypted(CryptoUtil.encryptAesGcm(req.cardNumber, encryptionKey));
		card = cardRepository.save(card);
		return toResponse(card, req.cardNumber);
	}

	@Transactional(readOnly = true)
	public Page<CardResponse> listOwn(String username, Pageable pageable) {
		User owner = userRepository.findByUsername(username).orElseThrow();
		return cardRepository.findAllByOwner(owner, pageable).map(c -> toResponseMasked(c));
	}

	@Transactional(readOnly = true)
	public Page<CardResponse> listAll(Pageable pageable) {
		return cardRepository.findAll(pageable).map(c -> toResponseMasked(c));
	}

	@Transactional(readOnly = true)
	public Page<CardResponse> searchOwn(String username, String searchTerm, Pageable pageable) {
		User owner = userRepository.findByUsername(username).orElseThrow();
		
		if (searchTerm == null || searchTerm.trim().isEmpty()) {
			return listOwn(username, pageable);
		}
		
		// Search by owner name (case insensitive)
		return cardRepository.findAllByOwnerAndOwnerNameContainingIgnoreCase(owner, searchTerm.trim(), pageable)
				.map(c -> toResponseMasked(c));
	}

	@Transactional
	public CardResponse updateStatusAdmin(Long cardId, CardStatus status) {
		Card card = cardRepository.findById(cardId).orElseThrow();
		card.setStatus(status);
		return toResponseMasked(card);
	}

	@Transactional
	public void deleteAdmin(Long cardId) { cardRepository.deleteById(cardId); }

	@Transactional
	public void requestBlockByUser(String username, Long cardId, String reason) {
		User user = userRepository.findByUsername(username).orElseThrow();
		Card card = cardRepository.findByIdAndOwner(cardId, user)
				.orElseThrow(() -> new IllegalArgumentException("Card not found or not owned by user"));
		
		if (card.getStatus() == CardStatus.BLOCKED) {
			throw new IllegalStateException("Card is already blocked");
		}
		
		// In a real application, this would create a request that admin needs to approve
		// For now, we'll just log the request
		System.out.println("User " + username + " requested to block card " + cardId + " with reason: " + reason);
		
		// For demonstration, we'll block the card immediately
		// In production, this should go through an approval process
		card.setStatus(CardStatus.BLOCKED);
		cardRepository.save(card);
	}

	private CardResponse toResponse(Card c, String plain) {
		CardResponse r = new CardResponse();
		r.id = c.getId();
		r.ownerName = c.getOwnerName();
		r.expiration = c.getExpiration();
		r.status = c.getStatus();
		r.balance = c.getBalance();
		r.maskedNumber = CryptoUtil.maskCardNumber(plain);
		return r;
	}

	private CardResponse toResponseMasked(Card c) {
		CardResponse r = new CardResponse();
		r.id = c.getId();
		r.ownerName = c.getOwnerName();
		r.expiration = c.getExpiration();
		r.status = c.getStatus();
		r.balance = c.getBalance();
		
		// Decrypt and mask the card number
		try {
			String decryptedNumber = CryptoUtil.decryptAesGcm(c.getCardNumberEncrypted(), encryptionKey);
			r.maskedNumber = CryptoUtil.maskCardNumber(decryptedNumber);
		} catch (Exception e) {
			// If decryption fails, show generic mask
			r.maskedNumber = "**** **** **** ****";
		}
		
		return r;
	}
}


