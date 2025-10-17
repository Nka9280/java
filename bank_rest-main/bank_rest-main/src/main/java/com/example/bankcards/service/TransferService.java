package com.example.bankcards.service;

import com.example.bankcards.dto.TransferDtos.CreateTransferRequest;
import com.example.bankcards.entity.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

@Service
public class TransferService {

	private final TransferRepository transferRepository;
	private final CardRepository cardRepository;
	private final UserRepository userRepository;

	public TransferService(TransferRepository transferRepository, CardRepository cardRepository, UserRepository userRepository) {
		this.transferRepository = transferRepository;
		this.cardRepository = cardRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public void transferOwn(String username, CreateTransferRequest req) {
		if (req.fromCardId.equals(req.toCardId)) {
			throw new IllegalArgumentException("from == to");
		}
		User user = userRepository.findByUsername(username).orElseThrow();
		Card from = cardRepository.findByIdAndOwner(req.fromCardId, user).orElseThrow(() -> new NoSuchElementException("from not found"));
		Card to = cardRepository.findByIdAndOwner(req.toCardId, user).orElseThrow(() -> new NoSuchElementException("to not found"));
		if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
			throw new IllegalStateException("Card not active");
		}
		if (from.getBalance().compareTo(req.amount) < 0) {
			throw new IllegalStateException("Insufficient funds");
		}
		from.setBalance(from.getBalance().subtract(req.amount));
		to.setBalance(to.getBalance().add(req.amount));
		Transfer t = new Transfer();
		t.setFromCard(from);
		t.setToCard(to);
		t.setAmount(req.amount);
		t.setPerformedBy(user);
		transferRepository.save(t);
	}
}



