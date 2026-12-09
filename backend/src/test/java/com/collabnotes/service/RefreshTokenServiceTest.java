package com.collabnotes.service;

import com.collabnotes.entity.RefreshToken;
import com.collabnotes.entity.User;
import com.collabnotes.exception.UnauthorizedException;
import com.collabnotes.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {
    @Mock RefreshTokenRepository repository;

    @Test
    void issueStoresOnlySha256Hash() throws Exception {
        RefreshTokenService service = new RefreshTokenService(repository, 60);
        User user = new User("Example", "user@example.com", "hash");
        when(repository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var issued = service.issue(user);

        var token = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(token.capture());
        String expectedHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(issued.rawToken().getBytes(StandardCharsets.UTF_8)));
        assertThat(token.getValue().getTokenHash()).isEqualTo(expectedHash);
        assertThat(token.getValue().getTokenHash()).isNotEqualTo(issued.rawToken());
    }

    @Test
    void rotationRevokesOldTokenAndIssuesReplacement() {
        RefreshTokenService service = new RefreshTokenService(repository, 60);
        User user = new User("Example", "user@example.com", "hash");
        RefreshToken old = new RefreshToken(user, "old-hash", java.time.Instant.now().plusSeconds(60));
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(old));
        when(repository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.rotate("raw-refresh");

        assertThat(result.user()).isSameAs(user);
        assertThat(result.replacement().rawToken()).isNotBlank();
        assertThat(old.getRevokedAt()).isNotNull();
        verify(repository, atLeastOnce()).save(any(RefreshToken.class));
    }

    @Test
    void revokedTokenIsRejected() {
        RefreshTokenService service = new RefreshTokenService(repository, 60);
        User user = new User("Example", "user@example.com", "hash");
        RefreshToken old = new RefreshToken(user, "old-hash", java.time.Instant.now().plusSeconds(60));
        old.revoke();
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(old));

        assertThatThrownBy(() -> service.rotate("raw-refresh"))
                .isInstanceOf(UnauthorizedException.class);
    }
}
