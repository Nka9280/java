package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthDtos.LoginRequest;
import com.example.bankcards.dto.AuthDtos.TokenResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider tokenProvider;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(AuthenticationManager authenticationManager,
						 JwtTokenProvider tokenProvider,
						 UserRepository userRepository,
						 PasswordEncoder passwordEncoder) {
		this.authenticationManager = authenticationManager;
		this.tokenProvider = tokenProvider;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
		Authentication auth = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(req.username, req.password)
		);
		String role = auth.getAuthorities().stream().findFirst().map(a -> a.getAuthority().replace("ROLE_", "")).orElse("USER");
		String token = tokenProvider.generateToken(req.username, role);
		return ResponseEntity.ok(new TokenResponse(token));
	}

	@PostMapping("/register")
	public ResponseEntity<TokenResponse> register(@Valid @RequestBody LoginRequest req) {
		if (userRepository.findByUsername(req.username).isPresent()) {
			return ResponseEntity.badRequest().build();
		}
		User u = new User();
		u.setUsername(req.username);
		u.setPasswordHash(passwordEncoder.encode(req.password));
		u.setRole(UserRole.USER);
		u.setEnabled(true);
		userRepository.save(u);
		String token = tokenProvider.generateToken(req.username, u.getRole().name());
		return ResponseEntity.ok(new TokenResponse(token));
	}
}


