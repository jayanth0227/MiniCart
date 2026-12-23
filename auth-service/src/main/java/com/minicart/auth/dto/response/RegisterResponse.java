package com.minicart.auth.dto.response;

import java.time.LocalDateTime;

public record RegisterResponse(
		
		Long id,
		String firstName,
		String lastName,
		String email,
		String username,
		String message,
		LocalDateTime createdAt
		
		) {
	
}