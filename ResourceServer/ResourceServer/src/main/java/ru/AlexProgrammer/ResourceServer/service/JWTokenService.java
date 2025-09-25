package ru.AlexProgrammer.ResourceServer.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;


@Slf4j
@Service
public class JWTokenService {

    private final SecretKey key;

    public JWTokenService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Long getUserIdFromJWT(String token) {
        log.info("Изъятие ID пользователя из JWT");
        Claims claims = Jwts.parser()
                .setSigningKey(key)
                .parseClaimsJws(token)
                .getBody();
        log.info("Изъятие ID пользователя из JWT успешно!");
        return Long.parseLong(claims.getSubject());
    }

    public boolean validateToken(String authToken) {
        try {
            log.info("Попытка валидации токена");
            Jwts.parser().setSigningKey(key).parseClaimsJws(authToken);
            log.info("Валидация успешна!");
            return true;
        } catch (SignatureException ex) {
            log.error("Неверная подпись токена");
        } catch (MalformedJwtException ex) {
            log.error("Неверный формат токена");
        } catch (ExpiredJwtException ex) {
            log.error("Токен просрочен");
        } catch (UnsupportedJwtException ex) {
            log.error("Токен не поддерживается");
        } catch (IllegalArgumentException ex) {
            log.error("Токен пуст или null");
        }
        log.error("Валидация не успешна!");
        return false;
    }
}

