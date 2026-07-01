package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.exception.NotFoundException;
import com.flipkart.freshtrack.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth == null ? null : auth.getName();
        return userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(email, email)
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }
}
