package com.biowaste.service;

import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.request.RegisterUserRequest;
import com.biowaste.model.dto.response.UserProfileResponse;
import com.biowaste.model.entity.User;
import com.biowaste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserProfileResponse getProfile(String email) {
        User user = getUserByEmail(email);
        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .mobile(user.getMobile())
                .email(user.getEmail())
                .company(user.getCompany())
                .state(user.getState() != null ? user.getState().getName() : null)
                .district(user.getDistrict() != null ? user.getDistrict().getName() : null)
                .city(user.getCity() != null ? user.getCity().getName() : null)
                .pincode(user.getPincode())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserProfileResponse updateProfile(String email, RegisterUserRequest req) {
        User user = getUserByEmail(email);
        user.setName(req.getName());
        user.setMobile(req.getMobile());
        user.setCompany(req.getCompany());
        user.setPincode(req.getPincode());
        user = userRepository.save(user);
        return getProfile(email);
    }

    @org.springframework.transaction.annotation.Transactional
    public UserProfileResponse updateProfile(String email, com.biowaste.model.dto.request.UpdateUserProfileRequest req) {
        User user = getUserByEmail(email);
        user.setName(req.getName());
        user.setMobile(req.getMobile());
        user.setCompany(req.getCompany());
        if (req.getPincode() != null) {
            user.setPincode(req.getPincode());
        }

        if (req.getState() != null) {
            stateRepository.findByName(req.getState()).ifPresent(user::setState);
        }
        if (req.getDistrict() != null) {
            districtRepository.findByName(req.getDistrict()).ifPresent(user::setDistrict);
        }
        if (req.getCity() != null) {
            cityRepository.findByName(req.getCity()).ifPresent(user::setCity);
        }

        user = userRepository.save(user);
        return getProfile(email);
    }
}
