package ru.AlexProgrammer.Auth.provider;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.AlexProgrammer.Auth.entity.User;
import ru.AlexProgrammer.Auth.dto.request.AddUserInSourceRequest;
import ru.AlexProgrammer.Auth.dto.request.SignUpRequest;
import ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT.ServiceJWT;


@Slf4j
@Component
public class ResourceProvider {

    private final WebClient webClient;
    private final ServiceJWT serviceJWT;
    private  String code;

    @Autowired
    public ResourceProvider(ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction,
                            ServiceJWT serviceJWT) {
        this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
        this.serviceJWT = serviceJWT;
    }

    public ResponseEntity<?> addUserProvider(User user, SignUpRequest request) {
        log.info("Регистрация нового пользователя -> {} в ResourceServer", user.getUsername());
        try {
            ResponseEntity<?> addServerResponse = webClient.post()
                    .uri("http://resource-server/api/resource/adduser")
                    .header("Authorization", "Bearer " +
                            serviceJWT.generateToken(user.getId()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(new AddUserInSourceRequest(
                            user.getId(),
                            user.getUsername(),
                            request.getEmail(),
                            request.getRole()))
                    .exchangeToMono(serverResponse -> {
                        if (serverResponse.statusCode().is2xxSuccessful()) {
                            return serverResponse.toEntity(String.class);
                        } else {
                            return serverResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Resource server error: {} - {}",
                                                serverResponse.statusCode(), errorBody);
                                        return Mono.error(new RuntimeException(
                                                "Resource server error: " + serverResponse.statusCode() + " - " + errorBody));
                                    });
                        }
                    })
                    .doOnSuccess(response ->
                            log.info("Получен ответ от ResourceServer -> {}", response.getStatusCode()))
                    .doOnError(error ->
                            log.error("Не удалось зарегистрировать пользователя", error))
                    .block();
            if (addServerResponse == null){
                log.error("Ответ от ResourceServer null");
                throw  new RuntimeException("answer ResourceServer is null");
            }else {
                log.info("Получен ответ от ResourceServer -> {}", addServerResponse.getStatusCode());
                return addServerResponse;
            }
        } catch (Exception e) {
            log.error("Не удалось зарегистрировать нового пользователя на resource server", e);
            throw new RuntimeException("Registration new user on resource-server is failed");
        }
    }

    private void getCode(@Value("${auth.code}") String code) {
        this.code = code;
    }
}
