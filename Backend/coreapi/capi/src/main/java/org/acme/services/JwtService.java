package org.acme.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtService
{
    public String generateToken(String userID, String branchID)
    {
        Instant now = Instant.now();

        return Jwt.subject(userID)
                .issuer("FCYTRANSACTION")
                .claim("branchID", branchID)
                .issuedAt(now)
                .expiresAt(now.plus(120, ChronoUnit.MINUTES))
                .sign();
    }
}