package com.intellibed.util;

import com.intellibed.entity.User;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IntelliBedException("Not authenticated", HttpStatus.UNAUTHORIZED);
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IntelliBedException("User not found", HttpStatus.UNAUTHORIZED));
    }

    public UUID getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
