package com.company.items.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT configuration prepared for future authentication integration.
 * Values are loaded from application*.yml under {@code app.security.jwt}.
 * Enforcement is intentionally not activated yet.
 */
@Data
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {

    /**
     * Secret used to sign/verify tokens. Must be overridden in production via environment variable.
     */
    private String secret = "change-me-in-production-use-env-var";

    /**
     * Access token time-to-live in milliseconds.
     */
    private long expirationMs = 3_600_000L;

    /**
     * Token issuer claim.
     */
    private String issuer = "items-service";

    /**
     * HTTP header that will carry the bearer token.
     */
    private String header = "Authorization";

    /**
     * Token prefix, typically "Bearer ".
     */
    private String prefix = "Bearer ";

    /**
     * When true, JWT filter will reject unauthenticated requests (not wired yet).
     */
    private boolean enabled = false;
}
