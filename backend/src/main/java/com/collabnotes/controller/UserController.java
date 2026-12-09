package com.collabnotes.controller;

import com.collabnotes.dto.UserResponse;
import com.collabnotes.exception.UnauthorizedException;
import com.collabnotes.service.AuthService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final AuthService authService;

    public UserController(AuthService authService) { this.authService = authService; }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> currentUser(Authentication authentication) {
        try {
            return ResponseEntity.ok(authService.currentUser(UUID.fromString(authentication.getName())));
        } catch (IllegalArgumentException exception) {
            throw new UnauthorizedException("Invalid authentication subject");
        }
    }
}
