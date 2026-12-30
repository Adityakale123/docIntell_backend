package com.docIntell.backend.dto;

import com.docIntell.backend.entity.Role;

public record UserDto(
        Long id,
        String username,
        String email,
        Role role){
}
