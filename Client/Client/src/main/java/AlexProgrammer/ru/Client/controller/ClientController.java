package AlexProgrammer.ru.Client.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ClientController {

    @GetMapping("/login-form")
    public String showLoginForm() {
        return "login-form";
    }
}
