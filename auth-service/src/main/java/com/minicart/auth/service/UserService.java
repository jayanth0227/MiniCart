package com.minicart.auth.service;

import com.minicart.auth.dto.request.LoginRequest;
import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.LoginResponse;
import com.minicart.auth.dto.response.RegisterResponse;

public interface UserService {

	RegisterResponse registerUser(RegisterRequest request);

	LoginResponse loginUser(LoginRequest request);

}