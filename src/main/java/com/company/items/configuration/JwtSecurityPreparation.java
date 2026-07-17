package com.company.items.configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Placeholder for JWT security wiring. Documents the intended integration points
 * without enforcing authentication yet.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtSecurityPreparation implements ApplicationRunner {

    private final JwtProperties jwtProperties;

    @Override
    public void run(ApplicationArguments args) {
        if (jwtProperties.isEnabled()) {
            log.warn("JWT is marked enabled in config, but security filter is not yet implemented. "
                    + "API remains open. Wire a OncePerRequestFilter / SecurityFilterChain before enabling in prod.");
        } else {
            log.info("JWT authentication is prepared (issuer={}, expirationMs={}) but disabled",
                    jwtProperties.getIssuer(),
                    jwtProperties.getExpirationMs());
        }
    }
}
