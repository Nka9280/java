package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class TransferDtos {
	public static class CreateTransferRequest {
		@NotNull public Long fromCardId;
		@NotNull public Long toCardId;
		@Positive public BigDecimal amount;
	}
}


