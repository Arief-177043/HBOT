package com.intellibed.pattern.singleton;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Singleton Pattern - Centralized application configuration holder.
 */
@Component
@Getter
public class AppConfiguration {

    private static AppConfiguration instance;

    private final String jwtSecret;
    private final long jwtExpirationMs;
    private final int reservationExpiryMinutes;
    private final String[] allowedOrigins;

    public AppConfiguration(
            @Value("${intellibed.jwt.secret}") String jwtSecret,
            @Value("${intellibed.jwt.expiration-ms}") long jwtExpirationMs,
            @Value("${intellibed.reservation.expiry-minutes}") int reservationExpiryMinutes,
            @Value("${intellibed.cors.allowed-origins}") String allowedOrigins) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
        this.reservationExpiryMinutes = reservationExpiryMinutes;
        this.allowedOrigins = allowedOrigins.split(",");
        instance = this;
    }

    public static AppConfiguration getInstance() {
        return instance;
    }
}
