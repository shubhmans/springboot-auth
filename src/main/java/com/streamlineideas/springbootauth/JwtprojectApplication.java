package com.streamlineideas.springbootauth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.streamlineideas.springbootauth.model.Role;
import com.streamlineideas.springbootauth.model.User;
import com.streamlineideas.springbootauth.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class JwtprojectApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtprojectApplication.class, args);
    }

    // Create a default admin and user for testing
    @Bean
    CommandLineRunner init(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("adminpass"))
                        .roles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER))
                        .build();
                userRepository.save(admin);
                System.out.println("Created default admin/adminpass");
            }
            if (userRepository.findByUsername("user").isEmpty()) {
                User user = User.builder()
                        .username("user")
                        .password(passwordEncoder.encode("userpass"))
                        .roles(Set.of(Role.ROLE_USER))
                        .build();
                userRepository.save(user);
                System.out.println("Created default user/userpass");
            }
        };
    }
}
