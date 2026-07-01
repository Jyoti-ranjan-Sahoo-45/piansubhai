package com.biowaste.controller;

import com.biowaste.model.dto.request.LoginRequest;
import com.biowaste.model.dto.request.RegisterUserRequest;
import com.biowaste.model.dto.request.RegisterVendorRequest;
import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.AuthResponse;
import com.biowaste.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/user")
    public ResponseEntity<ApiResponse<AuthResponse>> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        AuthResponse response = authService.registerUser(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/register/vendor")
    public ResponseEntity<ApiResponse<AuthResponse>> registerVendor(@Valid @RequestBody RegisterVendorRequest request) {
        AuthResponse response = authService.registerVendor(request);
        return ResponseEntity.ok(ApiResponse.success("Vendor registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
