package AlexProgrammer.ru.Client.controller;

import AlexProgrammer.ru.Client.dto.request.TokenExchangeRequest;
import AlexProgrammer.ru.Client.dto.response.ErrorResponse;
import AlexProgrammer.ru.Client.dto.response.JWTResponse;
import AlexProgrammer.ru.Client.provider.AuthServerProvider;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class OAuth2RestController {

    @Autowired
    AuthServerProvider provider;

    @PostMapping("/exchange-token")
    public ResponseEntity<?> exchangeCodeForToken(@RequestBody TokenExchangeRequest request,
                                                  HttpServletResponse response) {

        log.info("Получен запрос на обмен кода: {}", request.getCode());

        try {

            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("grant_type", "authorization_code");
            formData.add("code", request.getCode());
            formData.add("redirect_uri", request.getRedirectUri());
            formData.add("client_id", "my-client");
            formData.add("client_secret", "my-client-secret");

            JWTResponse jwtResponse = provider.getJwtRequest(request.getCode(), request.getId());

            if (jwtResponse != null) {

                log.info("Токен успешно получен для кода: {}", request.getCode());

                ResponseCookie jwtCookie = ResponseCookie.from("jwt", jwtResponse.getCode())
                        .httpOnly(true)
                        .secure(true)
                        .path("/")
                        .sameSite("Strict")
                        .build();

                response.addHeader("Set-Cookie", jwtCookie.toString());

                return ResponseEntity.ok().body(Map.of("message", "Authentication successful"));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("token is null "));
            }
        } catch (Exception e) {
            log.error("Ошибка при обмене кода на токен: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Ошибка аутентификации: " + e.getMessage()));
        }
    }
}
