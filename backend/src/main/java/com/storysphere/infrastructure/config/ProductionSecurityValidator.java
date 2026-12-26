package com.storysphere.infrastructure.config;

import com.storysphere.infrastructure.security.JwtProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.Arrays;

/**
 * Fails fast when production secrets are missing or too weak.
 */
@Configuration
public class ProductionSecurityValidator {

    private static final Logger log = LoggerFactory.getLogger(ProductionSecurityValidator.class);
    private static final String DEV_DEFAULT_SECRET = "StorySphereDevSecretKeyMustBeAtLeast32Chars!";

    @Bean
    ApplicationRunner validateProductionSecrets(JwtProperties jwtProperties, Environment environment) {
        return args -> {
            boolean prod = Arrays.asList(environment.getActiveProfiles()).contains("prod");
            String secret = jwtProperties.getSecret();

            if (secret == null || secret.length() < 32) {
                throw new IllegalStateException(
                        "storysphere.security.jwt.secret must be at least 32 characters (set STORYSPHERE_JWT_SECRET)"
                );
            }

            if (prod && (DEV_DEFAULT_SECRET.equals(secret) || secret.toLowerCase().contains("devsecret"))) {
                throw new IllegalStateException(
                        "Refusing to start with a development JWT secret while profile 'prod' is active. "
                                + "Set STORYSPHERE_JWT_SECRET to a strong random value."
                );
            }

            if (!prod && DEV_DEFAULT_SECRET.equals(secret)) {
                log.warn("Using the default development JWT secret. Override STORYSPHERE_JWT_SECRET before production.");
            }
        };
    }
}
