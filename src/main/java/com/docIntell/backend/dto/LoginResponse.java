package com.docIntell.backend.dto;

public record LoginResponse(
        String accessToken,
        UserDto user
) {
}
