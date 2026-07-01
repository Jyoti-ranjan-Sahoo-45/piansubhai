package com.biowaste.service;

import com.biowaste.config.JwtUtil;
import com.biowaste.exception.BadRequestException;
import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.request.LoginRequest;
import com.biowaste.model.dto.request.RegisterUserRequest;
import com.biowaste.model.dto.request.RegisterVendorRequest;
import com.biowaste.model.dto.response.AuthResponse;
import com.biowaste.model.entity.*;
import com.biowaste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public AuthResponse registerUser(RegisterUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (userRepository.existsByMobile(req.getMobile())) {
            throw new BadRequestException("Mobile number already registered");
        }

        State state = stateRepository.findById(req.getStateId())
                .orElseThrow(() -> new ResourceNotFoundException("State not found"));
        District district = districtRepository.findById(req.getDistrictId())
                .orElseThrow(() -> new ResourceNotFoundException("District not found"));
        City city = cityRepository.findById(req.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found"));

        User user = User.builder()
                .name(req.getName())
                .mobile(req.getMobile())
                .email(req.getEmail())
                .company(req.getCompany())
                .state(state)
                .district(district)
                .city(city)
                .pincode(req.getPincode())
                .password(passwordEncoder.encode(req.getPassword()))
                .active(true)
                .build();

        user = userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .time(java.time.LocalDateTime.now())
                .actor(user.getName())
                .action("User Registered")
                .entity(user.getEmail())
                .createdAt(java.time.LocalDateTime.now())
                .build());

        String token = jwtUtil.generateToken(user.getEmail(), "USER");

        return AuthResponse.builder()
                .token(token)
                .role("USER")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .build();
    }

    @Transactional
    public AuthResponse registerVendor(RegisterVendorRequest req) {
        if (vendorRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (vendorRepository.existsByContact(req.getContact())) {
            throw new BadRequestException("Contact number already registered");
        }

        State state = stateRepository.findById(req.getStateId())
                .orElseThrow(() -> new ResourceNotFoundException("State not found"));
        District district = districtRepository.findById(req.getDistrictId())
                .orElseThrow(() -> new ResourceNotFoundException("District not found"));
        City city = cityRepository.findById(req.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found"));

        Set<WasteCategory> preferredCategories = new HashSet<>();
        if (req.getPreferredCategoryIds() != null) {
            preferredCategories = new HashSet<>(wasteCategoryRepository.findAllById(req.getPreferredCategoryIds()));
        }

        Vendor vendor = Vendor.builder()
                .name(req.getName())
                .contact(req.getContact())
                .company(req.getCompany())
                .email(req.getEmail())
                .state(state)
                .district(district)
                .city(city)
                .pincode(req.getPincode())
                .password(passwordEncoder.encode(req.getPassword()))
                .active(true)
                .preferredCategories(preferredCategories)
                .build();

        vendor = vendorRepository.save(vendor);

        auditLogRepository.save(AuditLog.builder()
                .time(java.time.LocalDateTime.now())
                .actor(vendor.getName())
                .action("Vendor Registered")
                .entity(vendor.getEmail())
                .createdAt(java.time.LocalDateTime.now())
                .build());

        String token = jwtUtil.generateToken(vendor.getEmail(), "VENDOR");

        return AuthResponse.builder()
                .token(token)
                .role("VENDOR")
                .userId(vendor.getId())
                .name(vendor.getName())
                .email(vendor.getEmail())
                .build();
    }

    public AuthResponse login(LoginRequest req) {
        if ("USER".equalsIgnoreCase(req.getRole())) {
            User user = userRepository.findByEmail(req.getEmail())
                    .orElseThrow(() -> new BadRequestException("Invalid credentials"));

            if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                throw new BadRequestException("Invalid credentials");
            }
            if (!user.isActive()) {
                throw new BadRequestException("Account is deactivated");
            }

            String token = jwtUtil.generateToken(user.getEmail(), "USER");

            auditLogRepository.save(AuditLog.builder()
                    .time(java.time.LocalDateTime.now())
                    .actor(user.getName())
                    .action("User Login")
                    .entity(user.getEmail())
                    .createdAt(java.time.LocalDateTime.now())
                    .build());

            return AuthResponse.builder()
                    .token(token)
                    .role("USER")
                    .userId(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .build();

        } else if ("VENDOR".equalsIgnoreCase(req.getRole())) {
            Vendor vendor = vendorRepository.findByEmail(req.getEmail())
                    .orElseThrow(() -> new BadRequestException("Invalid credentials"));

            if (!passwordEncoder.matches(req.getPassword(), vendor.getPassword())) {
                throw new BadRequestException("Invalid credentials");
            }
            if (!vendor.isActive()) {
                throw new BadRequestException("Account is deactivated");
            }

            String token = jwtUtil.generateToken(vendor.getEmail(), "VENDOR");

            auditLogRepository.save(AuditLog.builder()
                    .time(java.time.LocalDateTime.now())
                    .actor(vendor.getName())
                    .action("Vendor Login")
                    .entity(vendor.getEmail())
                    .createdAt(java.time.LocalDateTime.now())
                    .build());

            return AuthResponse.builder()
                    .token(token)
                    .role("VENDOR")
                    .userId(vendor.getId())
                    .name(vendor.getName())
                    .email(vendor.getEmail())
                    .build();

        } else if ("ADMIN".equalsIgnoreCase(req.getRole())) {
            User admin = userRepository.findByEmail(req.getEmail())
                    .orElseThrow(() -> new BadRequestException("Invalid credentials"));

            if (!passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
                throw new BadRequestException("Invalid credentials");
            }

            String token = jwtUtil.generateToken(admin.getEmail(), "ADMIN");

            auditLogRepository.save(AuditLog.builder()
                    .time(java.time.LocalDateTime.now())
                    .actor(admin.getName())
                    .action("Admin Login")
                    .entity(admin.getEmail())
                    .createdAt(java.time.LocalDateTime.now())
                    .build());

            return AuthResponse.builder()
                    .token(token)
                    .role("ADMIN")
                    .userId(admin.getId())
                    .name(admin.getName())
                    .email(admin.getEmail())
                    .build();
        } else {
            throw new BadRequestException("Invalid role");
        }
    }
}
