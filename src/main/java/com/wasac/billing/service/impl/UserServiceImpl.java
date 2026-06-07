package com.wasac.billing.service.impl;

import com.wasac.billing.dto.AdminCreateUserRequest;
import com.wasac.billing.dto.UpdateUserRequest;
import com.wasac.billing.dto.UserDto;
import com.wasac.billing.entity.Role;
import com.wasac.billing.entity.User;
import com.wasac.billing.entity.NotificationType;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.mapper.UserMapper;
import com.wasac.billing.repository.RoleRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.service.NotificationService;
import com.wasac.billing.service.UserService;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return userMapper.toDto(findUser(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserDto createUser(AdminCreateUserRequest request) {
        String email = ValidationSupport.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new AppValidationException("Email already exists");
        }

        String roleName = ValidationSupport.normalizeRoleName(request.roleName());
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        User user = User.builder()
                .firstName(ValidationSupport.requireTrimmed(request.firstName(), "First name"))
                .lastName(ValidationSupport.requireTrimmed(request.lastName(), "Last name"))
                .email(email)
                .phone(ValidationSupport.requireTrimmed(request.phone(), "Phone number"))
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .emailVerified(Boolean.TRUE.equals(request.emailVerified()))
                .active(Boolean.TRUE.equals(request.active()))
                .build();

        user = userRepository.save(user);

        notificationService.notifyUser(
                user,
                "Account created",
                "An administrator created your IMS account.",
                NotificationType.SYSTEM_ANNOUNCEMENT
        );

        if (request.emailVerified()) {
            emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());
        }

        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request) {
        if (!hasAnyUpdateField(request)) {
            throw new AppValidationException("At least one field must be provided to update a user");
        }

        User user = findUser(id);
        String previousRole = user.getRole().getName();
        boolean wasActive = user.isActive();

        if (request.firstName() != null && !request.firstName().isBlank()) {
            user.setFirstName(ValidationSupport.requireTrimmed(request.firstName(), "First name"));
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            user.setLastName(ValidationSupport.requireTrimmed(request.lastName(), "Last name"));
        }
        if (request.email() != null && !request.email().isBlank()) {
            String email = ValidationSupport.normalizeEmail(request.email());
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new AppValidationException("Email already exists");
            }
            user.setEmail(email);
        }
        if (request.phone() != null && !request.phone().isBlank()) {
            user.setPhone(ValidationSupport.requireTrimmed(request.phone(), "Phone number"));
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        if (request.roleName() != null && !request.roleName().isBlank()) {
            String roleName = ValidationSupport.normalizeRoleName(request.roleName());
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            user.setRole(role);
        }
        if (request.emailVerified() != null) {
            user.setEmailVerified(request.emailVerified());
        }
        if (request.active() != null) {
            user.setActive(request.active());
        }

        user = userRepository.save(user);

        if (request.roleName() != null && !previousRole.equals(user.getRole().getName())) {
            notificationService.notifyUser(
                    user,
                    "Role updated",
                    "Your role was changed to " + user.getRole().getName() + ".",
                    NotificationType.ROLE_CHANGE
            );
            emailService.sendRoleChangeEmail(user.getEmail(), user.getFirstName(), user.getRole().getName());
        }

        if (request.active() != null && wasActive != user.isActive()) {
            notificationService.notifyUser(
                    user,
                    user.isActive() ? "Account activated" : "Account deactivated",
                    user.isActive()
                            ? "Your account is now active."
                            : "Your account has been deactivated.",
                    NotificationType.ACCOUNT_STATUS
            );
            emailService.sendAccountStatusEmail(user.getEmail(), user.getFirstName(), user.isActive());
        }

        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserDto setActive(Long id, boolean active) {
        return updateUser(id, new UpdateUserRequest(null, null, null, null, null, null, null, active));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUser(id);
        if ("ADMIN".equals(user.getRole().getName())) {
            long adminCount = userRepository.findAll().stream()
                    .filter(u -> "ADMIN".equals(u.getRole().getName()))
                    .count();
            if (adminCount <= 1) {
                throw new AppValidationException("Cannot delete the last administrator account");
            }
        }
        userRepository.delete(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private boolean hasAnyUpdateField(UpdateUserRequest request) {
        return (request.firstName() != null && !request.firstName().isBlank())
                || (request.lastName() != null && !request.lastName().isBlank())
                || (request.email() != null && !request.email().isBlank())
                || (request.phone() != null && !request.phone().isBlank())
                || (request.password() != null && !request.password().isBlank())
                || (request.roleName() != null && !request.roleName().isBlank())
                || request.emailVerified() != null
                || request.active() != null;
    }
}
