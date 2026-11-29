package br.edu.ufersa.ExporFersa.ExporFersaAPI.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class TokenService {
    
    @Value("${api.security.token.secret}")
    private String secret;
    public String generateToken(Auth auth) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.create()
                    .withIssuer("ExporFersaAPI")
                    .withSubject(auth.getId().toString())
                    .withClaim("role", auth.getRole().name())
                    .withExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                    .sign(algorithm);
    }

    public UUID validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            String subject = JWT.require(algorithm)
            .withIssuer("ExporFersaAPI")
            .build()
            .verify(token)
            .getSubject();
            return UUID.fromString(subject);
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            return null;
        }
    }
}
