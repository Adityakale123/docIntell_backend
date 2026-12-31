package com.docIntell.backend.controller;

import com.docIntell.backend.dto.LoginRequest;
import com.docIntell.backend.dto.LoginResponse;
import com.docIntell.backend.dto.RegisterUserRequest;
import com.docIntell.backend.dto.UserDto;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.repository.UserRepository;
import com.docIntell.backend.service.CustomUserDetail;
import com.docIntell.backend.service.JwtService;
import com.docIntell.backend.service.intefaces.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserServiceImpl userService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                loginRequest.username(),
                loginRequest.password()
        );

        Authentication authenticated = authenticationManager.authenticate(authentication);

        User user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(new CustomUserDetail(user));

        var response = new LoginResponse(token, new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));

        return  ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
        // Implement registration logic here

        UserDto userDto = userService.registerUser(registerUserRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);

    }

}
