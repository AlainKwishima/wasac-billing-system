package com.wasac.billing.service.impl;

import com.wasac.billing.dto.ChangePasswordRequest;
import com.wasac.billing.dto.UpdateProfileRequest;
import com.wasac.billing.dto.UserDto;
import com.wasac.billing.entity.User;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.mapper.UserMapper;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.ProfileService;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentProfile() {
        return userMapper.toDto(currentUserService.getCurrentUser());
    }

    @Override
    @Transactional
    public UserDto updateProfile(UpdateProfileRequest request) {
        User managed = currentUserService.getCurrentUser();
        String email = ValidationSupport.normalizeEmail(request.email());

        if (!email.equalsIgnoreCase(managed.getEmail()) && userRepository.existsByEmail(email)) {
            throw new AppValidationException("Email already exists");
        }

        managed.setFirstName(ValidationSupport.requireTrimmed(request.firstName(), "First name"));
        managed.setLastName(ValidationSupport.requireTrimmed(request.lastName(), "Last name"));
        managed.setEmail(email);
        managed.setPhone(ValidationSupport.requireTrimmed(request.phone(), "Phone number"));

        return userMapper.toDto(userRepository.save(managed));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User managed = currentUserService.getCurrentUser();

        if (!passwordEncoder.matches(request.currentPassword(), managed.getPassword())) {
            throw new AppValidationException("Current password is incorrect");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new AppValidationException("New password must be different from your current password");
        }

        managed.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(managed);
    }
}
