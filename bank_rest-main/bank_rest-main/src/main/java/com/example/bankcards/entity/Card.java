package com.example.bankcards.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "cards")
public class Card {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Stored encrypted; masked on read via util layer (not entity)
	@Column(name = "card_number_enc", nullable = false, unique = true, length = 512)
	private String cardNumberEncrypted;

	@Column(nullable = false, length = 100)
	private String ownerName;

	@Column(nullable = false)
	private YearMonth expiration;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CardStatus status = CardStatus.ACTIVE;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance = BigDecimal.ZERO;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false)
	private User owner;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getCardNumberEncrypted() { return cardNumberEncrypted; }
	public void setCardNumberEncrypted(String cardNumberEncrypted) { this.cardNumberEncrypted = cardNumberEncrypted; }

	public String getOwnerName() { return ownerName; }
	public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

	public YearMonth getExpiration() { return expiration; }
	public void setExpiration(YearMonth expiration) { this.expiration = expiration; }

	public CardStatus getStatus() { return status; }
	public void setStatus(CardStatus status) { this.status = status; }

	public BigDecimal getBalance() { return balance; }
	public void setBalance(BigDecimal balance) { this.balance = balance; }

	public User getOwner() { return owner; }
	public void setOwner(User owner) { this.owner = owner; }
}


