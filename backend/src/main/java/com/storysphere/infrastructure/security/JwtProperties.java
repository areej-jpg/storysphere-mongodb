package com.storysphere.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storysphere.security.jwt")
public class JwtProperties {

    /**
     * HMAC signing secret. Must be at least 32 characters for HS256.
     */
    private String secret;

    /**
     * Token lifetime in milliseconds (default 24h).
     */
    private long expirationMs = 86_400_000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}
