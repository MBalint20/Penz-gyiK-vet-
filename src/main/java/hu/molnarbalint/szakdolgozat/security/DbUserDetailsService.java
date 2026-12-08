package hu.molnarbalint.szakdolgozat.security;

import hu.molnarbalint.szakdolgozat.user.User;
import hu.molnarbalint.szakdolgozat.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

public class DbUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DbUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u=userRepository.findByUsername(username)
                .orElseThrow(()-> new UsernameNotFoundException("Nincs ilyen felhasználó: "+username));
        return
                org.springframework.security.core.userdetails.User
                        .withUsername(u.getUsername())
                        .password(u.getPasswordHash())
                        .authorities(List.of(() -> "ROLE_USER"))
                        .build();
    }
}
