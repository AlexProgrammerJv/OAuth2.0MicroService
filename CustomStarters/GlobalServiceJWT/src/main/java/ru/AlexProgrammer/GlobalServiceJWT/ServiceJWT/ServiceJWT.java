package ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Service
public class ServiceJWT {

    private final SecretKey key;
    private final int lifeTimeMs;

    public ServiceJWT(String secret, int lifeTimeMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.lifeTimeMs = lifeTimeMs;
    }

    public String generateToken(Long id) {

        log.info("Установка время жизни JWT токена");
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + lifeTimeMs);

        log.info("Генерация JWT токена");
        return Jwts.builder()
                .setSubject(Long.toString(id))
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }
}
