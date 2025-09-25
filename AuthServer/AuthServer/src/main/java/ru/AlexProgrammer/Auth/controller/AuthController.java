package ru.AlexProgrammer.Auth.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Slf4j
@Controller
public class AuthController {


    @GetMapping("/registration")
    public String showSignUp() {
        return "registration-form";
    }

    @GetMapping("/authentication-form")
    public String showAuthorizationForm() {
        return "authentication-form";
    }

    @GetMapping("/success-signup")
    public String showSuccessPage(@RequestParam(required = false) String username, Model model) {
        if (username != null) {
            model.addAttribute("username", username);
        }
        return "success-signup";
    }
}
