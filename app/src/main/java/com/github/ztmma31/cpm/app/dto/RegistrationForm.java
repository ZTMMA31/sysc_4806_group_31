package com.github.ztmma31.cpm.app.dto;

import com.github.ztmma31.cpm.app.UserType;
import com.github.ztmma31.cpm.app.entities.Program;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegistrationForm {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotNull
    private UserType userType = UserType.STUDENT;

    public RegistrationForm() {
    }


    /// Program, if the user being registered is a student.
    private Program program;
}

