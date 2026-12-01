package com.ticketSystem.infra.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.infra.security.jwt.JwtTokenGenerator;

class JwtTokenGeneratorTest
{
    private static final String USER_ID = "01JUSER123456789";
    private static final String TOKEN_VALUE = "generated.jwt.token";

    private static final Instant ISSUED_AT =
        Instant.parse("2026-11-17T12:00:00Z");

    private static final Duration TOKEN_EXPIRATION =
        Duration.ofMinutes(15);

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private User user;

    @Mock
    private Jwt jwt;

    private JwtTokenGenerator jwtTokenGenerator;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        Clock clock = Clock.fixed(ISSUED_AT, ZoneOffset.UTC);

        jwtTokenGenerator = new JwtTokenGenerator(
            jwtEncoder,
            TOKEN_EXPIRATION,
            clock
        );

        when(user.getId()).thenReturn(USER_ID);
        when(user.getRole()).thenReturn(Role.REQUESTER);
        when(jwt.getTokenValue()).thenReturn(TOKEN_VALUE);
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
            .thenReturn(jwt);
    }

    @Test
    void should_ReturnEncodedToken_When_UserIsValid()
    {
        String token = jwtTokenGenerator.generate(user);

        assertEquals(TOKEN_VALUE, token);
    }

    @Test
    void should_GenerateExpectedClaims_When_UserIsValid()
    {
        jwtTokenGenerator.generate(user);

        ArgumentCaptor<JwtEncoderParameters> captor =
            ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        JwtClaimsSet claims = captor.getValue().getClaims();

        assertEquals(USER_ID, claims.getSubject());
        assertEquals(ISSUED_AT, claims.getIssuedAt());
        assertEquals(
            ISSUED_AT.plus(TOKEN_EXPIRATION),
            claims.getExpiresAt()
        );
        assertEquals(
            Role.REQUESTER.name(),
            claims.getClaimAsString("role")
        );
    }
}
