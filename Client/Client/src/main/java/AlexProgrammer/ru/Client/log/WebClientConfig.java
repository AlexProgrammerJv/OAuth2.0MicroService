package AlexProgrammer.ru.Client.log;

import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private static final Logger log = LoggerFactory.getLogger(WebClientConfig.class);

    @Bean
    public WebClient webClient(WebClient.Builder builder, HttpSession session) {
        return builder
                .baseUrl("http://resource-server:8081")  // URL защищенного API
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .filter((request, next) -> {
                    // Добавляем JWT из сессии в заголовок
                    String jwt = (String) session.getAttribute("jwt");
                    if (jwt != null) {
                        request = ClientRequest.from(request)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                                .build();
                    }
                    return next.exchange(request);
                })
                .build();
    }
}
