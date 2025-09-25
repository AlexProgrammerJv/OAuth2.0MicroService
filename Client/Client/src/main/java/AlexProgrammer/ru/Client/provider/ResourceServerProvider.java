package AlexProgrammer.ru.Client.provider;

import AlexProgrammer.ru.Client.dto.request.UserAttributeRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Controller;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Controller
public class ResourceServerProvider {

    WebClient webClient;

    @Autowired
    public ResourceServerProvider(WebClient.Builder webClientBuilder,
                                  ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction) {
        this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
    }

    public UserAttributeRequest getAttributeUser(String token) {

        try {
            ResponseEntity<UserAttributeRequest> response = webClient.post()
                    .uri("http://resource-server/api/resource/attribute")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .exchangeToMono(serverResponse -> {
                        if (serverResponse.statusCode().is2xxSuccessful()) {
                            return serverResponse.toEntity(UserAttributeRequest.class);
                        } else {
                            return serverResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Auth server error: {} - {}",
                                                serverResponse.statusCode(), errorBody);
                                        return Mono.error(new RuntimeException(
                                                "Auth server error: " + serverResponse.statusCode()
                                                        + " - " + errorBody));
                                    });
                        }
                    })
                    .doOnSuccess(responseEntity ->
                            log.info("Получен ответ от AuthServer -> {}, attribute -> {}",
                                    responseEntity.getStatusCode(), responseEntity.getBody()))
                    .doOnError(error ->
                            log.error("Не удалось обменять auth code на JWT", error))
                    .block();

            assert response != null;

            if (response.getStatusCode().is2xxSuccessful()) {
                return (UserAttributeRequest) response.getBody();
            } else {
                log.error("Некорректный ответ от Auth Server -> {}, http status -> {}"
                        , response.getBody(), response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Не удалось вернуть атрибуты User! ->");
            throw new BadCredentialsException("Request is failed", e);
        }
        return null;
    }
}
