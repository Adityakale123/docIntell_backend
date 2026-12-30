package com.docIntell.backend.dto;

public record RegisterUserRequest(
        String username,
        String email,
        String password
) {
}
