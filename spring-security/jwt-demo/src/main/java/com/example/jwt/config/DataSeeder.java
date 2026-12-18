package com.example.jwt.config;

import com.example.jwt.user.AppUser;
import com.example.jwt.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Demo admin for learning only. Remove in real projects. */
@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository users, PasswordEncoder encoder) {
        return args -> users.save(new AppUser("admin", encoder.encode("admin123"), "ADMIN"));
    }
}
