package com.storysphere.presentation.controller;

import com.storysphere.application.dto.AuthenticationResult;
import com.storysphere.application.dto.LoginCommand;
import com.storysphere.application.dto.RegisterUserCommand;
import com.storysphere.application.dto.UserDto;
import com.storysphere.application.port.in.LoginUserUseCase;
import com.storysphere.application.port.in.RegisterUserUseCase;
import com.storysphere.presentation.dto.AuthResponse;
import com.storysphere.presentation.dto.LoginRequest;
import com.storysphere.presentation.dto.RegisterRequest;
import com.storysphere.presentation.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase, LoginUserUseCase loginUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthenticationResult result = registerUserUseCase.register(new RegisterUserCommand(
                request.username(),
                request.email(),
                request.password(),
                request.displayName()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(result));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthenticationResult result = loginUserUseCase.login(new LoginCommand(
                request.email(),
                request.password()
        ));
        return ResponseEntity.ok(toResponse(result));
    }

    private static AuthResponse toResponse(AuthenticationResult result) {
        UserDto user = result.user();
        return new AuthResponse(
                result.accessToken(),
                result.tokenType(),
                result.expiresInMs(),
                new UserResponse(user.id(), user.username(), user.email(), user.displayName())
        );
    }
}
