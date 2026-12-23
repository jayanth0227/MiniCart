package com.minicart.auth.service;

import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.RegisterResponse;

public interface UserService {

    RegisterResponse registerUser(RegisterRequest request);

}