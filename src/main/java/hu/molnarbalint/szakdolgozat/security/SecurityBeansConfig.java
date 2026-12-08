package hu.molnarbalint.szakdolgozat.security;

import hu.molnarbalint.szakdolgozat.user.User;
import hu.molnarbalint.szakdolgozat.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class SecurityBeansConfig {


    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository){
        return loginInput -> {
            User user = userRepository.findByUsername(loginInput)
                    .or(()->userRepository.findByEmail(loginInput))
                    .orElseThrow(()->new org.springframework.security.core.userdetails.UsernameNotFoundException("Nincs ilyen user: "+loginInput));
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPasswordHash())
                    .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                    .build();
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
        provider.setPasswordEncoder(encoder);
        return provider;
    }
}
