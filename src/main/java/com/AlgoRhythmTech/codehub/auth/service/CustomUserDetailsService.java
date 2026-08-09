package com.AlgoRhythmTech.codehub.auth.service;

import com.AlgoRhythmTech.codehub.auth.entity.User;
import com.AlgoRhythmTech.codehub.auth.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail)
            throws UsernameNotFoundException {

        String identity = usernameOrEmail.trim();

        User user = userRepository
                .findByUsername(identity)
                .or(() -> userRepository.findByEmail(identity))
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid username or email"
                        )
                );

        if (!user.isEnabled()) {
            throw new UsernameNotFoundException(
                    "User account is disabled"
            );
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole())
                .disabled(!user.isEnabled())
                .build();
    }
}