package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

	public static class LoginRequest {
		@NotBlank
		public String username;
		@NotBlank
		public String password;
	}

	public static class TokenResponse {
		public String token;
		public TokenResponse(String token) { this.token = token; }
	}
}


