package ru.AlexProgrammer.AuthServerTest.authControllerTest;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.reactive.server.WebTestClient;
import ru.AlexProgrammer.AuthServerTest.JUnitSpringBootBase;
import ru.AlexProgrammer.AuthServerTest.testModels.newUser.NewUser;
import ru.AlexProgrammer.AuthServerTest.servicesTest.jwtokenServiceTest.JWTokenServiceTest;

import java.util.HashSet;

public class AuthControllerTest extends JUnitSpringBootBase {

    @Autowired
    WebTestClient testClient;

    JWTokenServiceTest tokenServiceTest;

    private NewUser createNewUer(){
        return new NewUser(
                "Alex",
                "Alex@mail.ru",
                "12345",
                new HashSet<>());
    }

    @Test
    void createdNewUserRequest(){
        NewUser testUser = new NewUser(
                "Alex",
                "Alex@mail.ru",
                "54321",
                new HashSet<>());

        ResponseEntity<?> postRequestSignUp = testClient.post()
                .uri("http://localhost:8081/auth/signin")
                .bodyValue(createNewUer())
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(ResponseEntity.class)
                .returnResult().getResponseBody();

        Assertions.assertNotNull(postRequestSignUp.getBody());
        Assertions.assertTrue(postRequestSignUp.getStatusCode().is2xxSuccessful());
    }

    @Test
    void authenticationUserRequest(){
        NewUser testUser = new NewUser(
                "Alex",
                "Alex@mail.ru",
                "12345",
                new HashSet<>());

        ResponseEntity<?> postRequestSignIn = testClient.post()
                .uri("http://localhost:8081/auth/signin")
                .bodyValue(createNewUer())
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ResponseEntity.class)
                .returnResult().getResponseBody();

        Assertions.assertNotNull(postRequestSignIn.getBody());

        if (postRequestSignIn.getBody() != null) {
            Assertions.assertEquals(postRequestSignIn.getBody().toString(),
                    tokenServiceTest.generateToken(createNewUer()));
        }
        Assertions.assertTrue(postRequestSignIn.getStatusCode().is2xxSuccessful());
    }
}
