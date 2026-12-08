package hu.molnarbalint.szakdolgozat.user;

import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder=new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(String name, String username, String email, String rawPassword){
        if(userRepository.existsByUsername(username)){
            throw new IllegalArgumentException("A felhasználónév már foglalt.");
        }
        if(userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Az email már használatban van.");
        }

        User user=new User();
        user.setName(name);
        user.setUsername(username);
        user.setEmail(email);

        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);
    }
}
