package com.storysphere.application.port.in;

import com.storysphere.application.dto.AuthenticationResult;
import com.storysphere.application.dto.RegisterUserCommand;

/**
 * Registers a new user and returns a JWT for immediate session use.
 */
public interface RegisterUserUseCase {

    AuthenticationResult register(RegisterUserCommand command);
}
