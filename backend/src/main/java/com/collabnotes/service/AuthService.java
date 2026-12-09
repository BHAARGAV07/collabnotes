package com.collabnotes.service;

import com.collabnotes.dto.AuthResponse;
import com.collabnotes.dto.AuthRequests.LoginRequest;
import com.collabnotes.dto.AuthRequests.RegisterRequest;
import com.collabnotes.dto.UserResponse;
import com.collabnotes.entity.User;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.exception.UnauthorizedException;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.security.JwtService;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        try {
            User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
            return UserResponse.from(userRepository.save(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("An account with this email already exists");
        }
    }

    @Transactional
    public LoginResult login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash()) || !"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        RefreshTokenService.IssuedRefreshToken refresh = refreshTokenService.issue(user);
        return new LoginResult(new AuthResponse(jwtService.createAccessToken(user), UserResponse.from(user)), refresh);
    }

    @Transactional
    public LoginResult refresh(String rawRefreshToken) {
        RefreshTokenService.RotationResult rotation = refreshTokenService.rotate(rawRefreshToken);
        User user = rotation.user();
        return new LoginResult(new AuthResponse(jwtService.createAccessToken(user), UserResponse.from(user)), rotation.replacement());
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(UUID userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public void logout(String rawRefreshToken) { refreshTokenService.revoke(rawRefreshToken); }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    public record LoginResult(AuthResponse response, RefreshTokenService.IssuedRefreshToken refreshToken) {}
}
