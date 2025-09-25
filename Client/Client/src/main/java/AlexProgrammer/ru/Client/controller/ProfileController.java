package AlexProgrammer.ru.Client.controller;

import AlexProgrammer.ru.Client.dto.request.UserAttributeRequest;
import AlexProgrammer.ru.Client.provider.ResourceServerProvider;
import AlexProgrammer.ru.Client.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


@Slf4j
@Controller
public class ProfileController {


    private JwtService jwtService;
    private ResourceServerProvider provider;

    @Autowired
    public ProfileController(JwtService jwtService, ResourceServerProvider provider) {
        this.jwtService = jwtService;
        this.provider = provider;
    }

    @GetMapping("/profile")
    public String getProfile(Model model, HttpServletRequest request) {
        String jwt = jwtService.getJwtFromCookie(request);
        log.info("Отправка JWT на ResourceServer -> {}", jwt);

        if (jwt == null) {
            log.info("Jwt is null");
            model.addAttribute("error", "Требуется авторизация");
            return "profile";
        }

        try {
            UserAttributeRequest attribute = provider.getAttributeUser(jwt);

            String dateString2 = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"));

            if (attribute != null) {
                model.addAttribute("username", attribute.getUsername());
                model.addAttribute("email", attribute.getEmail());
                model.addAttribute("registrationDate", dateString2);
                model.addAttribute("role", attribute.getRole());
                return "profile";
            } else {
                log.error("Attribute is null");
                model.addAttribute("error", "Не удалось загрузить данные профиля");
                return "profile";
            }
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage());
            model.addAttribute("error", "Ошибка сервера: " + e.getMessage());
            return "profile";
        }
    }
}