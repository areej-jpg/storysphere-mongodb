package com.storysphere.application.port.in;

import com.storysphere.application.dto.AuthenticationResult;
import com.storysphere.application.dto.LoginCommand;

/**
 * Authenticates a user and returns a JWT access token.
 */
public interface LoginUserUseCase {

    AuthenticationResult login(LoginCommand command);
}
