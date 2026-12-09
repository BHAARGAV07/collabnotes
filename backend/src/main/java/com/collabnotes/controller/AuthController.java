package com.collabnotes.controller;

import com.collabnotes.dto.AuthResponse;
import com.collabnotes.dto.AuthRequests.LoginRequest;
import com.collabnotes.dto.AuthRequests.RegisterRequest;
import com.collabnotes.dto.MessageResponse;
import com.collabnotes.dto.UserResponse;
import com.collabnotes.service.AuthService;
import com.collabnotes.service.RefreshTokenService;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    public static final String REFRESH_COOKIE = "collabnotes_refresh";
    private final AuthService authService;
    private final boolean cookieSecure;
    private final long refreshLifetime;

    public AuthController(AuthService authService,
                          @Value("${app.auth.cookie-secure}") boolean cookieSecure,
                          @Value("${app.auth.refresh-token-expiration}") long refreshLifetime) {
        this.authService = authService;
        this.cookieSecure = cookieSecure;
        this.refreshLifetime = refreshLifetime;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request);
        return withRefreshCookie(result.refreshToken()).body(result.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(value = REFRESH_COOKIE, required = false) String rawRefreshToken) {
        AuthService.LoginResult result = authService.refresh(rawRefreshToken);
        return withRefreshCookie(result.refreshToken()).body(result.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(
            @CookieValue(value = REFRESH_COOKIE, required = false) String rawRefreshToken) {
        authService.logout(rawRefreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie().toString())
                .body(new MessageResponse("Logged out successfully"));
    }

    private ResponseEntity.BodyBuilder withRefreshCookie(RefreshTokenService.IssuedRefreshToken token) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, token.rawToken())
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ofSeconds(refreshLifetime))
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private ResponseCookie clearCookie() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true).secure(cookieSecure).sameSite("Lax")
                .path("/api/v1/auth").maxAge(Duration.ZERO).build();
    }
}
