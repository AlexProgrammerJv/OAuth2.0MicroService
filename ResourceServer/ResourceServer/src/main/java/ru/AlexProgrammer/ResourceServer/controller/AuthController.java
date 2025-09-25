package ru.AlexProgrammer.ResourceServer.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.AlexProgrammer.ResourceServer.dto.response.AttributeResponse;
import ru.AlexProgrammer.ResourceServer.dto.response.MessageResponse;
import ru.AlexProgrammer.ResourceServer.dto.request.SignUpRequest;
import ru.AlexProgrammer.ResourceServer.entity.User;
import ru.AlexProgrammer.ResourceServer.repository.UserRepository;
import ru.AlexProgrammer.ResourceServer.service.RoleService;


import java.util.HashSet;
import java.util.Optional;


@Slf4j
@RestController
@RequestMapping("/api/resource")
public class AuthController {

    private UserRepository userRepository;

    private RoleService roleService;

    @Autowired
    public AuthController(RoleService roleService,
                          UserRepository userRepository) {
        this.roleService = roleService;
        this.userRepository = userRepository;
    }

    @PostMapping("/adduser")
    public ResponseEntity<?> addUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Ошибка аутентификации!");
        }
        log.info("Проверка, что userName и email не заняты");
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username уже используется!"));
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email уже используется!"));
        }
        try {
            log.info("Создание нового пользователя");
            User user = new User(signUpRequest.getId(), signUpRequest.getUsername(), signUpRequest.getEmail());
            log.info("Назначение ролей");
            user.setRoles(new HashSet<>(roleService.purposeOfRole(signUpRequest.getRole())));
            userRepository.save(user);
            log.info("Новый пользователь успешно добавлен!");
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            log.error("Не удалось зарегистрировать нового пользователя на resource server");
            throw new RuntimeException("Error! Created new user on resource server is failed!");
        }
    }

    @PostMapping("/attribute")
    public ResponseEntity<?> getAttributeUser() {
        log.info("Получаем аутентификацию из SecurityContext");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Проверка authentication на null и ошибки");
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Ошибка аутентификации!");
        }
        try {
            log.info("Извлечение данных пользователя");
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
            if (user.isPresent()) {
                AttributeResponse response = new AttributeResponse(
                        user.get().getUsername(),
                        user.get().getEmail(),
                        user.get().getRoles().toString());
                log.info("Успешна отправка аттрибутов");
                return ResponseEntity.ok(response);
            } else return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Извлечь аттрибуты пользователя не удалось!", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
