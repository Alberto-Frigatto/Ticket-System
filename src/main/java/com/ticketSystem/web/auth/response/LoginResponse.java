package com.ticketSystem.web.auth.response;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
    public static LoginResponse fromAccessToken(String AccessToken, long expiresIn)
    {
        return new LoginResponse(AccessToken, "Bearer", expiresIn);
    }
}
