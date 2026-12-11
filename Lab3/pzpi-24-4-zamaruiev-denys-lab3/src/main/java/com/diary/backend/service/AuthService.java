package com.diary.backend.service;

import com.diary.backend.dto.request.LoginRequest;
import com.diary.backend.dto.request.RegisterRequest;
import com.diary.backend.dto.response.AuthResponse;
import com.diary.backend.entity.User;
import com.diary.backend.entity.UserLlmProfile;
import com.diary.backend.entity.UserPrivacySettings;
import com.diary.backend.entity.enums.Role;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.repository.UserLlmProfileRepository;
import com.diary.backend.repository.UserPrivacySettingsRepository;
import com.diary.backend.repository.UserRepository;
import com.diary.backend.security.JwtService;
import com.diary.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserPrivacySettingsRepository privacySettingsRepository;
    private final UserLlmProfileRepository llmProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Користувач із таким email вже зареєстрований");
        }

        Instant now = Instant.now();
        User user = User.builder()
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .role(Role.USER)
                .timezone(request.timezone() != null && !request.timezone().isBlank()
                        ? request.timezone() : "Europe/Kyiv")
                .locale(request.locale() != null && !request.locale().isBlank()
                        ? request.locale() : "uk")
                .isActive(true)
                .createdAt(now)
                .build();

        user = userRepository.save(user);

        // Privacy
        UserPrivacySettings privacySettings = UserPrivacySettings.builder()
                .user(user)
                .llmConsent(false)
                .retentionDays(30)
                .autoDeleteRaw(false)
                .updatedAt(now)
                .build();
        privacySettingsRepository.save(privacySettings);

        // AI
        UserLlmProfile llmProfile = UserLlmProfile.builder()
                .user(user)
                .customInstruction("")
                .summaryTime(LocalTime.of(22, 0))
                .build();
        llmProfileRepository.save(llmProfile);

        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Користувача не знайдено"));

        if (!user.isActive()) {
            throw new BadRequestException("Обліковий запис заблоковано адміністратором");
        }

        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }
}