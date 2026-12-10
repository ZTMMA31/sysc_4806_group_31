package com.github.ztmma31.cpm.app.security;

import com.github.ztmma31.cpm.app.entities.User;
import com.github.ztmma31.cpm.app.entities.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Loads a login account from the student, professor table or coordinator table. */
@AllArgsConstructor
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOpt = users.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return build(user.getUsername(), user.getPassword(), user.getUserType().getInternalName());
        }

        throw new UsernameNotFoundException("Invalid username or password");
    }

    private UserDetails build(String username, String password, String role) {
        return org.springframework.security.core.userdetails.User.
            withUsername(username)
            .password(password)
            .roles(role)
            .build();
    }
}
