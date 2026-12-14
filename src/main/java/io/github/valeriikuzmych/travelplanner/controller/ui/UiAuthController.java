package io.github.valeriikuzmych.travelplanner.controller.ui;

import io.github.valeriikuzmych.travelplanner.dto.RegistrationRequest;
import io.github.valeriikuzmych.travelplanner.exception.UserRegistrationException;
import io.github.valeriikuzmych.travelplanner.service.user.UserService;
import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
public class UiAuthController {

    private final UserService userService;

    public UiAuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String authPage(Model model) {

        model.addAttribute("user", new RegistrationRequest());

        return "login";
    }


    @GetMapping("/register")
    public String registerPage(Model model) {

        model.addAttribute("user", new RegistrationRequest());

        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("user") RegistrationRequest user,
                                 BindingResult bindingResult,
                                 Model model) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(user);
            return "redirect:/login?registered";
        } catch (UserRegistrationException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }


}
