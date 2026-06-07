package com.wasac.billing.security;

import com.wasac.billing.entity.User;
import com.wasac.billing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            if (user.getId() != null) {
                return userRepository.findById(user.getId())
                        .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authentication required"));
            }
            if (user.getEmail() != null) {
                return userRepository.findByEmail(user.getEmail())
                        .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authentication required"));
            }
        }

        String email = null;
        if (principal instanceof UserDetails details) {
            email = details.getUsername();
        } else if (principal instanceof String s && !"anonymousUser".equals(s)) {
            email = s;
        } else {
            email = auth.getName();
        }

        if (email == null || email.isBlank()) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authentication required"));
    }

    public boolean hasRole(String role) {
        return SecurityUtils.hasRole(role);
    }
}
