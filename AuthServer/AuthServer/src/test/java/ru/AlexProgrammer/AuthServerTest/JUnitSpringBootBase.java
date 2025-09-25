package ru.AlexProgrammer.AuthServerTest;

import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureWebClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.ActiveProfiles;
import ru.AlexProgrammer.Auth.AuthServer;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, classes = AuthServer.class)
@AutoConfigureWebClient
public class JUnitSpringBootBase {
    @TestConfiguration
    static class TestSecurityConfiguration {
    }
}
