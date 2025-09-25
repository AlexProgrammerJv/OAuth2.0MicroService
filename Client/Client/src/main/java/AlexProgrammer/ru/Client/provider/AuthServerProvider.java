package AlexProgrammer.ru.Client.provider;

import AlexProgrammer.ru.Client.dto.response.JWTResponse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class AuthServerProvider {

    private final WebClient webClient;


    @Autowired
    public AuthServerProvider(WebClient.Builder webClientBuilder,
                              ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction) {
        this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
    }

    public JWTResponse getJwtRequest(String code, String id) {


        log.info("Отправка кода аунтефикации на сервер -> {}", code);

        try {
            ResponseEntity<JWTResponse> response = webClient.post()
                    .uri("http://auth-server/auth/get/token")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(new JWTResponse(code, id))
                    .exchangeToMono(serverResponse -> {
                        if (serverResponse.statusCode().is2xxSuccessful()) {
                            return serverResponse.toEntity(JWTResponse.class);
                        } else {
                            return serverResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Auth server error: {} - {}",
                                                serverResponse.statusCode(), errorBody);
                                        return Mono.error(new RuntimeException(
                                                "Auth server error: " + serverResponse.statusCode() + " - " + errorBody));
                                    });
                        }
                    })
                    .doOnSuccess(responseEntity ->
                            log.info("Получен ответ от AuthServer -> {}, токен -> {}",
                                    responseEntity.getStatusCode(), responseEntity.getBody()))
                    .doOnError(error ->
                            log.error("Не удалось обменять auth code на JWT", error))
                    .block();

            assert response != null;

            if (response.getStatusCode().is2xxSuccessful()) {
                return (JWTResponse) response.getBody();
            } else {
                log.error("Некорректный ответ от Auth Server -> {}, http status -> {}"
                        , response.getBody(), response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Ошибка при обмене кода на токен", e);
            throw new BadCredentialsException("Request is failed", e);
        }
        return null;
    }
}
