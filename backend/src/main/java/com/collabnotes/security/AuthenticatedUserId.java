package com.collabnotes.security;

import com.collabnotes.exception.UnauthorizedException;
import java.util.UUID;
import org.springframework.security.core.Authentication;

public final class AuthenticatedUserId {
    private AuthenticatedUserId() {
    }

    public static UUID from(Authentication authentication) {
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException exception) {
            throw new UnauthorizedException("Invalid authentication subject");
        }
    }
}
