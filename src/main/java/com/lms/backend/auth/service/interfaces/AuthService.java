package com.lms.backend.auth.service.interfaces;
import com.lms.backend.auth.dto.AuthResponse;
import com.lms.backend.auth.dto.LoginRequest;
import com.lms.backend.auth.dto.RegisterRequest;

public interface AuthService {

    void registerAdmin(RegisterRequest request);

    void registerStudent(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}