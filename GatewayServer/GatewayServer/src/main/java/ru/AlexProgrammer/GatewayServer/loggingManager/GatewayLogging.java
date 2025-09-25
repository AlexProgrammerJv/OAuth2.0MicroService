package ru.AlexProgrammer.GatewayServer.loggingManager;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.support.FileExistsMode;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;

import java.io.File;

@Configuration
@EnableIntegration
public class GatewayLogging {


        @Bean("gatewayAccessLogChannel")
        public MessageChannel gatewayAccessLogChannel() {
            return new DirectChannel();
        }

        @Bean("gatewayErrorLogChannel")
        public MessageChannel gatewayErrorLogChannel() {
            return new DirectChannel();
        }

        @Autowired
        LoggingService loggingService;

        @Bean
        public IntegrationFlow accessLogFlow() {
            return IntegrationFlow.from(gatewayAccessLogChannel())
                    .transform(Message.class, loggingService::createAccessLogEntryJson)
                    .handle(Files.outboundAdapter(new File("logs/access"))
                            .fileNameGenerator(m -> "access.log")
                            .fileExistsMode(FileExistsMode.APPEND))
                    .get();
        }

        @Bean
        public IntegrationFlow errorLogFlow() {
            return IntegrationFlow.from(gatewayErrorLogChannel())
                    .transform(Message.class, loggingService::createErrorLogEntryJson)
                    .handle(Files.outboundAdapter(new File("logs/errors"))
                            .fileNameGenerator(m -> "errors.log")
                            .fileExistsMode(FileExistsMode.APPEND))
                    .get();
        }
}
