package com.collabnotes.dto;

import com.collabnotes.entity.User;
import java.util.UUID;

public record UserResponse(UUID id, String fullName, String email, String status) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getStatus());
    }
}
