package com.github.ztmma31.cpm.app;

import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.UserRepository;
import com.github.ztmma31.cpm.app.security.AppUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppUserDetailsServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final AppUserDetailsService service = new AppUserDetailsService(users);

    @Test
    void studentLoadsWithStudentRole() {
        Student s = new Student();
        s.setUsername("stud_1");
        s.setPassword("password");
        when(users.findByUsername("stud_1")).thenReturn(Optional.of(s));

        UserDetails d = service.loadUserByUsername("stud_1");

        assertThat(d.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_" + UserType.STUDENT.getInternalName());
    }

    @Test
    void professorLoadsWithProfRole() {
        Professor p = new Professor();
        p.setUsername("prof_1");
        p.setPassword("password");
        when(users.findByUsername("prof_1")).thenReturn(Optional.of(p));

        UserDetails d = service.loadUserByUsername("prof_1");

        assertThat(d.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_" + UserType.PROFESSOR.getInternalName());
    }

    @Test
    void unknownUserIsRejected() {
        when(users.findByUsername("x")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("x"));
    }
}
