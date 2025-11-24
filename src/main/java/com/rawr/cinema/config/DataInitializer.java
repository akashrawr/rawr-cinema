package com.rawr.cinema.config;

import com.rawr.cinema.entity.User;
import com.rawr.cinema.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByUsername("rawr")) {
            User admin = new User();
            admin.setUsername("rawr");
            admin.setPassword(passwordEncoder.encode("rawr"));
            admin.setEmail("admin@cinema.com");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            
            System.out.println("Default admin user created: username=rawr, password=rawr");
        }
    }
}