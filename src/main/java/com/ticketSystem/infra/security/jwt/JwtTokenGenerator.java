package com.ticketSystem.infra.security.jwt;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.ticketSystem.domain.user.User;

@Component
public final class JwtTokenGenerator
{
    private final JwtEncoder jwtEncoder;
    private final Duration tokenExpiration;
    private final Clock clock;

    public JwtTokenGenerator(
        JwtEncoder jwtEncoder,
        Duration tokenExpiration,
        Clock clock
    ) {
        this.jwtEncoder = jwtEncoder;
        this.tokenExpiration = tokenExpiration;
        this.clock = clock;
    }

    public String generate(User user)
    {
        Instant issuedAt = clock.instant();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(user.getId())
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(tokenExpiration))
            .claim("role", user.getRole().name())
            .build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
            )
        ).getTokenValue();
    }
}
