package ru.AlexProgrammer.AuthServerTest.servicesTest.jwtokenServiceTest;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import ru.AlexProgrammer.Auth.security.UserPrincipal;
import ru.AlexProgrammer.AuthServerTest.testModels.newUser.NewUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JWTokenServiceTest {

    private final SecretKey key;
    private final int lifeTimeMs;


    public JWTokenServiceTest(@Value("${jwt.secret}") String secret,
                          @Value("${jwt.lifeTimeMs}") int lifeTimeMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.lifeTimeMs = lifeTimeMs;
    }

    public String generateToken(Authentication authentication) {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + lifeTimeMs);

        return Jwts.builder()
                .setSubject(Long.toString(userPrincipal.getId()))
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String generateToken(NewUser user) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + lifeTimeMs);

        return Jwts.builder()
                .setSubject(Long.toString(user.getId()))
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }
}
