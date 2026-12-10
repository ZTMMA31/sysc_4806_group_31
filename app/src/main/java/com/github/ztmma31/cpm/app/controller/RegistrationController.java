package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.UserType;
import com.github.ztmma31.cpm.app.dto.RegistrationForm;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.ProfessorRepository;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import com.github.ztmma31.cpm.app.entities.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor
@Controller
public class RegistrationController {
    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegistration(Model model) {
        logger.info("RegistrationController GET on /register");

        model.addAttribute(
            "registrationForm",
            new RegistrationForm()
        );

        return "registration";
    }

    @PostMapping("/register")
    public String processRegistration(
        @Valid @ModelAttribute("registrationForm") RegistrationForm form,
        BindingResult bindingResult,
        HttpServletResponse response) {
        String username = form.getUsername();

        logger.info("RegistrationController POST on /register");
        logger.info("    Username: {}", username);
        logger.info("    Role: {}", form.isProfessor() ? UserType.PROFESSOR.getInternalName() : UserType.STUDENT.getInternalName());

        if (bindingResult.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "registration";
        }

        if (anyUserExistsWithUsername(username)) {
            form.setPassword("");
            bindingResult.rejectValue("username", "duplicateUsername", "Username is already registered.");
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            return "registration";
        }

        String encodedPassword = passwordEncoder.encode(form.getPassword());
        if (form.isProfessor()) {
            Professor professor = new Professor();
            professor.setUsername(username);
            professor.setPassword(encodedPassword);

            professorRepository.save(professor);
        } else {
            Student student = new Student();
            student.setUsername(username);
            student.setPassword(encodedPassword);

            studentRepository.save(student);
        }

        logger.info("RegistrationController STATUS saved new user to database");
        logger.info("RegistrationController REDIRECT to /login");

        return "redirect:/login";
    }

    private boolean anyUserExistsWithUsername(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

}
