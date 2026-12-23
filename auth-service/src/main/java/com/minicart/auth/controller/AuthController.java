package com.minicart.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.RegisterResponse;
import com.minicart.auth.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
	
	private  final UserService userService;
	
	public AuthController(UserService userService) {
		this.userService = userService;
	}
	
	@PostMapping("/register")
	public ResponseEntity<RegisterResponse> registerUser(@Valid @RequestBody RegisterRequest request){
		
		RegisterResponse response = userService.registerUser(request);
		
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
		
	}

}
