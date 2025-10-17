package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDtos.*;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
public class CardController {

	private final CardService cardService;

	public CardController(CardService cardService) {
		this.cardService = cardService;
	}

	@PostMapping
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	public ResponseEntity<CardResponse> create(@AuthenticationPrincipal UserDetails principal,
											   @Valid @RequestBody CreateCardRequest req) {
		return ResponseEntity.ok(cardService.createForUser(principal.getUsername(), req));
	}

	@GetMapping
	@PreAuthorize("hasRole('USER')")
	public Page<CardResponse> myCards(@AuthenticationPrincipal UserDetails principal, 
									  @RequestParam(required = false) String search,
									  Pageable pageable) {
		if (search != null && !search.trim().isEmpty()) {
			return cardService.searchOwn(principal.getUsername(), search, pageable);
		}
		return cardService.listOwn(principal.getUsername(), pageable);
	}

	@GetMapping("/all")
	@PreAuthorize("hasRole('ADMIN')")
	public Page<CardResponse> allCards(Pageable pageable) {
		return cardService.listAll(pageable);
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CardResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
		return ResponseEntity.ok(cardService.updateStatusAdmin(id, req.status));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		cardService.deleteAdmin(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/request-block")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Void> requestBlock(@AuthenticationPrincipal UserDetails principal,
											@PathVariable Long id,
											@Valid @RequestBody BlockCardRequest req) {
		cardService.requestBlockByUser(principal.getUsername(), id, req.reason);
		return ResponseEntity.noContent().build();
	}
}


