package com.minicart.auth.dto.response;

public record LoginResponse (
		
		String accessToken,
		String tokenType,
		long expiresIn,
		String message
		
		) {
	
}
