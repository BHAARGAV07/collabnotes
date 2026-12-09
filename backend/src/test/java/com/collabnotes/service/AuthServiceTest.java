package com.collabnotes.service;

import com.collabnotes.dto.AuthRequests.LoginRequest;
import com.collabnotes.dto.AuthRequests.RegisterRequest;
import com.collabnotes.entity.User;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.exception.UnauthorizedException;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock RefreshTokenService refreshTokenService;
    @InjectMocks AuthService authService;

    @Test
    void registrationNormalizesEmailAndHashesPassword() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = authService.register(new RegisterRequest("Example User", " User@Example.COM ", "StrongPass1"));

        assertThat(response.email()).isEqualTo("user@example.com");
        var user = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(user.capture());
        assertThat(user.getValue().getPasswordHash()).isEqualTo("bcrypt-hash");
        verify(passwordEncoder).encode("StrongPass1");
    }

    @Test
    void duplicateEmailIsRejected() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Example", "user@example.com", "StrongPass1")))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsAccessTokenAndSafeUser() {
        User user = new User("Example User", "user@example.com", "bcrypt-hash");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("StrongPass1", "bcrypt-hash")).thenReturn(true);
        when(jwtService.createAccessToken(user)).thenReturn("access-token");
        var refresh = new RefreshTokenService.IssuedRefreshToken("raw-refresh", java.time.Instant.now().plusSeconds(60));
        when(refreshTokenService.issue(user)).thenReturn(refresh);

        var result = authService.login(new LoginRequest("user@example.com", "StrongPass1"));

        assertThat(result.response().accessToken()).isEqualTo("access-token");
        assertThat(result.response().user().email()).isEqualTo("user@example.com");
        verify(passwordEncoder).matches("StrongPass1", "bcrypt-hash");
    }

    @Test
    void unknownAccountUsesGenericCredentialError() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("missing@example.com", "StrongPass1")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }
}
