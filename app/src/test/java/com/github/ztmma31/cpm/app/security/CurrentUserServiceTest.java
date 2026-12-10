package com.github.ztmma31.cpm.app.security;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.ztmma31.cpm.app.UserType;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.ProfessorRepository;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class CurrentUserServiceTest {

    private final StudentRepository students = mock(StudentRepository.class);
    private final ProfessorRepository professors = mock(ProfessorRepository.class);
    private final CurrentUserService service = new CurrentUserService(students, professors);

    private static Authentication login(String username, String role) {
        return new UsernamePasswordAuthenticationToken(
            username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    private static Student student(String username) {
        Student s = new Student();
        s.setUsername(username);
        return s;
    }

    private static Professor professor(String username) {
        Professor p = new Professor();
        p.setUsername(username);
        return p;
    }

    @Test
    void studentAuthenticationResolvesToStudent() {
        Student s = student("Max Bui");
        when(students.findByUsername("Max Bui")).thenReturn(Optional.of(s));

        assertThat(service.findStudent(login("Max Bui", UserType.STUDENT.getInternalName()))).hasValue(s);
        assertThat(service.requireStudent(login("Max Bui", UserType.STUDENT.getInternalName()))).isSameInstanceAs(s);
    }

    @Test
    void professorAuthenticationResolvesToProfessor() {
        Professor p = professor("Abdullah Kadri");
        when(professors.findByUsername("Abdullah Kadri")).thenReturn(Optional.of(p));

        assertThat(service.findProfessor(login("Abdullah Kadri", UserType.PROFESSOR.getInternalName()))).hasValue(p);
        assertThat(service.requireProfessor(login("Abdullah Kadri", UserType.PROFESSOR.getInternalName()))).isSameInstanceAs(p);
    }

    @Test
    void professorCannotBeResolvedAsStudent() {
        Authentication babak = login("Babak", UserType.PROFESSOR.getInternalName());

        assertThat(service.findStudent(babak)).isEmpty();
        assertThrows(AccessDeniedException.class, () -> service.requireStudent(babak));
        verifyNoInteractions(students);
    }

    @Test
    void studentCannotBeResolvedAsProfessor() {
        Authentication zaneywaney = login("Zane", UserType.STUDENT.getInternalName());

        assertThat(service.findProfessor(zaneywaney)).isEmpty();
        assertThrows(AccessDeniedException.class, () -> service.requireProfessor(zaneywaney));
        verifyNoInteractions(professors);
    }

    @Test
    void roleDecidesWhichTableIsUsedWhenBothHaveTheSameUsername() {
        Student s = student("Teddy");
        Professor p = professor("Teddy");
        when(students.findByUsername("Teddy")).thenReturn(Optional.of(s));
        when(professors.findByUsername("Teddy")).thenReturn(Optional.of(p));

        assertThat(service.findProfessor(login("Teddy", UserType.PROFESSOR.getInternalName()))).hasValue(p);
        assertThat(service.findStudent(login("Teddy", UserType.STUDENT.getInternalName()))).hasValue(s);

        assertThat(service.findProfessor(login("Teddy", UserType.STUDENT.getInternalName()))).isEmpty();
        assertThat(service.findStudent(login("Teddy", UserType.PROFESSOR.getInternalName()))).isEmpty();
    }

    @Test
    void requireThrowsWhenTheAccountIsMissing() {
        when(students.findByUsername("ghost")).thenReturn(Optional.empty());
        when(professors.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> service.requireStudent(login("ghost", UserType.STUDENT.getInternalName())));
        assertThrows(AccessDeniedException.class, () -> service.requireProfessor(login("ghost", UserType.PROFESSOR.getInternalName())));
    }

    @Test
    void nullAuthenticationResolvesToNothing() {
        assertThat(service.findStudent(null)).isEmpty();
        assertThat(service.findProfessor(null)).isEmpty();
    }

    @Test
    void anonymousAuthenticationResolvesToNothing() {
        Authentication anon = new AnonymousAuthenticationToken(
            "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));

        assertThat(service.findStudent(anon)).isEmpty();
        assertThat(service.findProfessor(anon)).isEmpty();
        verifyNoInteractions(students, professors);
    }
}
