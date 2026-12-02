package bank_application.service;

import bank_application.dto.RegisterRequest;
import bank_application.dto.LoginRequest;
import bank_application.dto.LoginResponse;
import bank_application.dto.UserResponse;

public interface AuthService {

    // Register customer
    UserResponse register(RegisterRequest request);

    // Login customer or admin
    LoginResponse login(LoginRequest request);
}