package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.UserType;
import com.github.ztmma31.cpm.app.entities.User;
import com.github.ztmma31.cpm.app.entities.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.Optional;

@RequiredArgsConstructor
@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private final UserRepository userRepository;

    @GetMapping({"/","/home"})
    public String home(
        Model model,
        Principal principal
    ) {
        logger.info("HomeController GET on /, /home");

        // Find user
        Optional<User> userOpt = userRepository.findByUsername(principal.getName());
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        User user = userOpt.get();

        // Attributes for templating
        String username = user.getUsername();
        UserType type = user.getUserType();

        model.addAttribute("name", username);
        model.addAttribute("role", type);

        logger.info("    Username: {}", username);
        logger.info("    Type: {}", type.getInternalName());

        return "home";
    }
}
