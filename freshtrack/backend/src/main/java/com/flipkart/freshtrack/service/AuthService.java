package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.AuthDtos.CurrentUserResponse;
import com.flipkart.freshtrack.dto.AuthDtos.LoginRequest;
import com.flipkart.freshtrack.dto.AuthDtos.LoginResponse;
import com.flipkart.freshtrack.dto.WarehouseDto;
import com.flipkart.freshtrack.entity.Role;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.entity.UserWarehouseMapping;
import com.flipkart.freshtrack.entity.Warehouse;
import com.flipkart.freshtrack.exception.ForbiddenException;
import com.flipkart.freshtrack.repository.UserRepository;
import com.flipkart.freshtrack.repository.UserWarehouseMappingRepository;
import com.flipkart.freshtrack.repository.WarehouseRepository;
import com.flipkart.freshtrack.security.JwtService;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserWarehouseMappingRepository mappingRepository;
    private final WarehouseRepository warehouseRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(UserRepository userRepository,
                       UserWarehouseMappingRepository mappingRepository,
                       WarehouseRepository warehouseRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.mappingRepository = mappingRepository;
        this.warehouseRepository = warehouseRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

          System.out.println("===== AUTH SERVICE LOGIN CALLED =====");

          UserEntity user = userRepository
    .findByUsernameIgnoreCaseOrEmailIgnoreCase(
        request.usernameOrEmail(),
        request.usernameOrEmail())
    .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

System.out.println("==================================");
System.out.println("Email      : " + user.getEmail());
System.out.println("Active     : " + user.isActive());
System.out.println("Input Pass : [" + request.password() + "]");
System.out.println("DB Hash    : " + user.getPasswordHash());

boolean matches = passwordEncoder.matches(request.password(), user.getPasswordHash());

System.out.println("Matches    : " + matches);
System.out.println("==================================");

if (!user.isActive() || !matches) {
    throw new BadCredentialsException("Invalid credentials");
}

System.out.println("JFT0: after line 70 ===============");
    
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("userId", user.getId());
        User principal = new User(user.getEmail(), user.getPasswordHash(), List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        
        // String token = jwtService.generateToken(principal, claims);
        // return new LoginResponse(token, "Bearer", user.getId(), user.getUsername(), user.getEmail(), user.getRole(), getWarehouses(user));
    
    try {
    String token = jwtService.generateToken(principal, claims);

    System.out.println("JWT Generated Successfully");
    System.out.println("Token = " + token);

    return new LoginResponse(
            token,
            "Bearer",
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole(),
            getWarehouses(user)
    );

} catch (Exception e) {
    System.out.println("JWT Generation Failed");
     System.out.println("e.printStackTrace()"); 
    throw e;
}
    
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse me() {
        UserEntity user = currentUserService.getCurrentUser();
        if (!user.isActive()) {
            throw new ForbiddenException("User is inactive");
        }
        return new CurrentUserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), getWarehouses(user));
    }


    private List<WarehouseDto> getWarehouses(UserEntity user) {
        if (user.getRole() == Role.CENTRAL_ADMIN) {
            return warehouseRepository.findByActiveTrueOrderByWarehouseIdAsc().stream().map(Mapper::toWarehouseDto).toList();
        }
        return mappingRepository.findByUserId(user.getId()).stream()
                .map(UserWarehouseMapping::getWarehouse)
                .sorted(Comparator.comparing(Warehouse::getWarehouseId))
                .map(Mapper::toWarehouseDto)
                .toList();
    }
}
