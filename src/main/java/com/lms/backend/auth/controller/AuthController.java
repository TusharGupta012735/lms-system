package com.lms.backend.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lms.backend.auth.dto.AuthResponse;
import com.lms.backend.auth.dto.LoginRequest;
import com.lms.backend.auth.dto.RegisterRequest;
import com.lms.backend.auth.service.interfaces.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/admin")
    public ResponseEntity<AuthResponse> registerAdmin(
            @Valid @RequestBody RegisterRequest request) {

        authService.registerAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse("Admin Registered Successfully"));
    }

    @PostMapping("/register/student")
    public ResponseEntity<AuthResponse> registerStudent(
            @Valid @RequestBody RegisterRequest request) {

        authService.registerStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse("Student Registered Successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

}