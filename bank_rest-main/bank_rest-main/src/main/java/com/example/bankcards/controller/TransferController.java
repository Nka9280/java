package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferDtos.CreateTransferRequest;
import com.example.bankcards.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

	private final TransferService transferService;

	public TransferController(TransferService transferService) {
		this.transferService = transferService;
	}

	@PostMapping
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Void> create(@AuthenticationPrincipal UserDetails principal,
										 @Valid @RequestBody CreateTransferRequest req) {
		transferService.transferOwn(principal.getUsername(), req);
		return ResponseEntity.noContent().build();
	}
}



