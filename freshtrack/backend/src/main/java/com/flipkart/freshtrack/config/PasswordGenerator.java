package com.flipkart.freshtrack.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordGenerator implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;

    public PasswordGenerator(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String hash = passwordEncoder.encode("password");

        System.out.println("========================================");
        System.out.println("PASSWORD : password");
        System.out.println("HASH     : " + hash);
        System.out.println("========================================");
    }
}