package ru.AlexProgrammer.GatewayServer.loggingManager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class LoggingFilter implements GlobalFilter {

    private final MessageChannel accessLogChannel;
    private final MessageChannel errorLogChannel;

    public LoggingFilter(
            @Qualifier("gatewayAccessLogChannel") MessageChannel accessLogChannel,
            @Qualifier("gatewayErrorLogChannel") MessageChannel errorLogChannel) {

        this.accessLogChannel = accessLogChannel;
        this.errorLogChannel = errorLogChannel;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> {
                    long duration = System.currentTimeMillis() - startTime;

                    try {
                        // Логирование доступа
                        org.springframework.messaging.Message<ServerWebExchange> accessMessage = MessageBuilder
                                .withPayload(exchange)
                                .setHeader("duration", duration)
                                .setHeader("startTime", startTime)
                                .build();
                        accessLogChannel.send(accessMessage);

                    }catch (Exception e){
                        log.error("Failed to send access log message", e);
                    }
                    // Логирование ошибок (если статус 5xx или 4xx)
                    if (exchange.getResponse().getStatusCode() != null &&
                            (exchange.getResponse().getStatusCode().is5xxServerError() ||
                                    exchange.getResponse().getStatusCode().is4xxClientError())) {

                        org.springframework.messaging.Message<ServerWebExchange> errorMessage = MessageBuilder
                                .withPayload(exchange)
                                .setHeader("duration", duration)
                                .build();
                        errorLogChannel.send(errorMessage);
                    }
                }));
    }
}
