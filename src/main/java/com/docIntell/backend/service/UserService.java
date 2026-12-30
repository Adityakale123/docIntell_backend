package com.docIntell.backend.service;

import com.docIntell.backend.dto.RegisterUserRequest;
import com.docIntell.backend.dto.UserDto;
import com.docIntell.backend.entity.Role;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.repository.UserRepository;
import com.docIntell.backend.service.intefaces.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserServiceImpl {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto registerUser(@Valid RegisterUserRequest registerUserRequest) {

        if(registerUserRequest.username().isBlank()){
            throw new IllegalArgumentException("Username cannot be blank");
        }
        if (userRepository.existsByUsername(registerUserRequest.username())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(registerUserRequest.username());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setEmail(registerUserRequest.email());
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);
        return new UserDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole()
        );

    }
}
