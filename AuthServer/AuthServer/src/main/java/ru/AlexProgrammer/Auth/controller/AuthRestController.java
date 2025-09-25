package ru.AlexProgrammer.Auth.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.AlexProgrammer.Auth.dto.request.GetTokenRequest;
import ru.AlexProgrammer.Auth.dto.request.SignUpRequest;
import ru.AlexProgrammer.Auth.dto.response.AuthResponse;
import ru.AlexProgrammer.Auth.dto.response.JWTResponse;
import ru.AlexProgrammer.Auth.dto.request.LoginRequest;
import ru.AlexProgrammer.Auth.entity.User;
import ru.AlexProgrammer.Auth.provider.ResourceProvider;
import ru.AlexProgrammer.Auth.repository.UserRepository;
import ru.AlexProgrammer.Auth.security.UserPrincipal;
import ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT.ServiceJWT;

import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthRestController {

    private AuthenticationManager authenticationManager;

    private ServiceJWT serviceJWT;

    private UserDetailsService userDetailsService;

    private String code;

    private UserRepository userRepository;

    private ResourceProvider provider;

    private PasswordEncoder passwordEncoder;

    @Autowired
    public AuthRestController(AuthenticationManager authenticationManager, ResourceProvider provider,
                              PasswordEncoder passwordEncoder, UserRepository userRepository,
                              @Value("${auth.code}") String code, UserDetailsService userDetailsService,
                              ServiceJWT serviceJWT) {
        this.authenticationManager = authenticationManager;
        this.provider = provider;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.code = code;
        this.userDetailsService = userDetailsService;
        this.serviceJWT = serviceJWT;
    }

    @PostMapping("/authentication")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Аутентификация через Spring Security");
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            log.info("Сохранение аутентификации в SecurityContext");
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("Извлечение UserDetails из authentication");
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            log.info("Возврат auth code и user id клиенту");
            return ResponseEntity.ok(new AuthResponse(this.code, String.valueOf(userPrincipal.getId())));
        } catch (BadCredentialsException e) {
            log.error("Аутентификация не удалась!", e);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/get/token")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody GetTokenRequest getTokenRequest) {

        log.info("Аутентификация client по secret.code, code -> {}", getTokenRequest.getCode());

        if (getTokenRequest.getCode().equals(code)) {
            try {
                log.info("Генерация jwt");
                String jwt = serviceJWT.generateToken(Long.parseLong(getTokenRequest.getId()));
                log.info("Возврат токена клиенту -> {}", jwt);
                JWTResponse response = new JWTResponse(jwt);
                return ResponseEntity.ok(response);
            } catch (BadCredentialsException e) {
                log.error("Аутентификация не удалась!", e);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        User user = new User(signUpRequest.getUsername(),
                passwordEncoder.encode(signUpRequest.getPassword()));
        try {
            log.info("Проверка, что user name не занят");

            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                log.error("Error: user name уже используется!");
                return ResponseEntity.badRequest().body("Username already exists");
            }

            log.info("Создание нового пользователя на AuthServer");

            user = userRepository.save(user);

            ResponseEntity<?> response = provider.addUserProvider(user, signUpRequest);

            if (response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok().body(
                        Map.of("redirectUrl", "http://localhost:8080/auth-server/success-signup?username="
                                + signUpRequest.getUsername()));
            } else userRepository.delete(user);
        } catch (Exception e) {
            log.error("Не удалось зарегистрировать нового пользователя!");
            if (userRepository.existsByUsername(user.getUsername())) userRepository.delete(user);
        }
        return ResponseEntity.badRequest().body("Registration failed");
    }
}
