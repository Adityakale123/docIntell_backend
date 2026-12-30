package com.docIntell.backend.service.intefaces;

import com.docIntell.backend.dto.RegisterUserRequest;
import com.docIntell.backend.dto.UserDto;
import jakarta.validation.Valid;

public interface UserServiceImpl {
    UserDto registerUser(@Valid RegisterUserRequest registerUserRequest);
}
