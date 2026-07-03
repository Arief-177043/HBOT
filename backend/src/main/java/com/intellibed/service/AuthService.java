package com.intellibed.service;

import com.intellibed.dto.AuthResponse;
import com.intellibed.dto.LoginRequest;
import com.intellibed.dto.UserProfileDto;
import com.intellibed.entity.User;
import com.intellibed.enums.AuditAction;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.mapper.CommonMapper;
import com.intellibed.repository.UserRepository;
import com.intellibed.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final CommonMapper commonMapper;
    private final AuditService auditService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IntelliBedException("User not found", HttpStatus.NOT_FOUND));

        String token = jwtTokenProvider.generateToken(user);
        auditService.log(AuditAction.LOGIN, "User", user.getId(), user.getUsername(),
                "User logged in", null, null);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs())
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    @Transactional
    public void logout(String username) {
        userRepository.findByUsername(username).ifPresent(user ->
                auditService.log(AuditAction.LOGOUT, "User", user.getId(), username,
                        "User logged out", null, null));
    }

    public UserProfileDto getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IntelliBedException("User not found", HttpStatus.NOT_FOUND));
        return commonMapper.toProfileDto(user);
    }
}
