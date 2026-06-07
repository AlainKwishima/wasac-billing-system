package com.wasac.billing.security;

import com.wasac.billing.entity.User;
import com.wasac.billing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .or(() -> findById(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private java.util.Optional<User> findById(String subject) {
        try {
            long id = Long.parseLong(subject);
            return userRepository.findById(id);
        } catch (NumberFormatException ignored) {
            return java.util.Optional.empty();
        }
    }
}
