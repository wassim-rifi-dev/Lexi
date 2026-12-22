package dev.wassim.lexi.features.security.service;

import dev.wassim.lexi.common.exception.UserNotFoundException;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.model.enums.AccountStatus;
import dev.wassim.lexi.features.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LexiUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + username));

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPasswordHash())
            .roles(user.getRole().name())
            .accountLocked(user.getStatus() == AccountStatus.SUSPENDED || user.getStatus() == AccountStatus.BANNED)
            .disabled(user.getStatus() == AccountStatus.DELETION_PENDING)
            .build();
    }
}
