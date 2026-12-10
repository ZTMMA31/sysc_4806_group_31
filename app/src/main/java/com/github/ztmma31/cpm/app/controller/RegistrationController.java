package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.UserType;
import com.github.ztmma31.cpm.app.dto.RegistrationForm;
import com.github.ztmma31.cpm.app.entities.Coordinator;
import com.github.ztmma31.cpm.app.entities.CoordinatorRepository;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.ProfessorRepository;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import com.github.ztmma31.cpm.app.entities.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RequiredArgsConstructor
@Controller
public class RegistrationController {
    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final CoordinatorRepository coordinatorRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegistration(Model model) {
        logger.info("RegistrationController GET on /register");

        model.addAttribute(
            "registrationForm",
            new RegistrationForm()
        );

        // Replace with User.values() once coordinator is implemented
        model.addAttribute("userTypes", Set.of(UserType.STUDENT, UserType.PROFESSOR, UserType.COORDINATOR));

        model.addAttribute("programs", Program.values());

        return "registration";
    }

    @PostMapping("/register")
    public String processRegistration(
        @Valid @ModelAttribute("registrationForm") RegistrationForm form,
        BindingResult bindingResult,
        HttpServletResponse response
    ) {

        logger.info("RegistrationController POST on /register");

        if (bindingResult.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "registration";
        }

        String username = form.getUsername();

        logger.info("    Username: {}", username);
        logger.info("    Role: {}", form.getUserType().getInternalName());

        if (anyUserExistsWithUsername(username)) {
            form.setPassword("");
            bindingResult.rejectValue("username", "duplicateUsername", "Username is already registered.");
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            return "registration";
        }

        if (form.getUserType() == UserType.STUDENT && form.getProgram() == null) {
            bindingResult.rejectValue("program", "required", "Please select your engineering program.");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "registration";
        }

        String encodedPassword = passwordEncoder.encode(form.getPassword());
        switch (form.getUserType()) {
            case STUDENT -> {
                Student student = new Student();
                student.setUsername(username);
                student.setPassword(encodedPassword);
                student.setProgram(form.getProgram());

                studentRepository.save(student);
            }
            case PROFESSOR -> {
                Professor professor = Professor.of(username, encodedPassword);
                professorRepository.save(professor);
            }
            case COORDINATOR -> {
                Coordinator coordinator = new Coordinator();
                coordinator.setUsername(username);
                coordinator.setPassword(encodedPassword);

                coordinatorRepository.save(coordinator);
            }
            default -> throw new ResponseStatusException(
                HttpStatus.NOT_IMPLEMENTED, "User type not implemented: " + form.getUserType().getDisplayName());
        }

        logger.info("RegistrationController STATUS saved new user to database");
        logger.info("RegistrationController REDIRECT to /login");

        return "redirect:/login";
    }

    private boolean anyUserExistsWithUsername(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

}
