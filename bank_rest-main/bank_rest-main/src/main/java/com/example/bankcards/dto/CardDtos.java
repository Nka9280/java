package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.YearMonth;

public class CardDtos {

	public static class CreateCardRequest {
		@NotBlank public String cardNumber; // plain, will be encrypted
		@NotBlank public String ownerName;
		@NotNull public YearMonth expiration; // yyyy-MM
		@PositiveOrZero public BigDecimal initialBalance = BigDecimal.ZERO;
	}

	public static class UpdateStatusRequest {
		@NotNull public CardStatus status;
	}

	public static class BlockCardRequest {
		@NotNull public Long cardId;
		@NotBlank public String reason;
	}

	public static class CardResponse {
		public Long id;
		public String maskedNumber;
		public String ownerName;
		public YearMonth expiration;
		public CardStatus status;
		public BigDecimal balance;
	}
}


