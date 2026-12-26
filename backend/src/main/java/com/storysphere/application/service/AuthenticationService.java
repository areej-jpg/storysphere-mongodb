package com.storysphere.application.service;

import com.storysphere.application.dto.AuthenticationResult;
import com.storysphere.application.dto.LoginCommand;
import com.storysphere.application.dto.RegisterUserCommand;
import com.storysphere.application.dto.UserDto;
import com.storysphere.application.port.in.LoginUserUseCase;
import com.storysphere.application.port.in.RegisterUserUseCase;
import com.storysphere.application.port.out.PasswordHasher;
import com.storysphere.application.port.out.TokenProvider;
import com.storysphere.domain.exception.DuplicateResourceException;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.User;
import com.storysphere.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Application service for user registration and login.
 */
@Service
public class AuthenticationService implements RegisterUserUseCase, LoginUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthenticationService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public AuthenticationResult register(RegisterUserCommand command) {
        String username = command.username().trim();
        String email = command.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordHasher.hash(command.password()))
                .displayName(blankToNull(command.displayName()))
                .active(true)
                .build();

        User saved = userRepository.save(user);
        return toAuthResult(saved);
    }

    @Override
    public AuthenticationResult login(LoginCommand command) {
        String email = command.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::invalidLogin);

        if (!user.isActive() || !passwordHasher.matches(command.password(), user.getPasswordHash())) {
            throw InvalidCredentialsException.invalidLogin();
        }

        return toAuthResult(user);
    }

    private AuthenticationResult toAuthResult(User user) {
        return new AuthenticationResult(
                tokenProvider.generateToken(user),
                "Bearer",
                tokenProvider.getExpirationMs(),
                new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName())
        );
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
