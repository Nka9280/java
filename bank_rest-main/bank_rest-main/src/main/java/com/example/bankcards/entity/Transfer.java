package com.example.bankcards.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class Transfer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "from_card_id", nullable = false)
	private Card fromCard;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "to_card_id", nullable = false)
	private Card toCard;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "performed_by_user_id", nullable = false)
	private User performedBy;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public Card getFromCard() { return fromCard; }
	public void setFromCard(Card fromCard) { this.fromCard = fromCard; }

	public Card getToCard() { return toCard; }
	public void setToCard(Card toCard) { this.toCard = toCard; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

	public User getPerformedBy() { return performedBy; }
	public void setPerformedBy(User performedBy) { this.performedBy = performedBy; }
}


