package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.UserDtos.AssignWarehousesRequest;
import com.flipkart.freshtrack.dto.UserDtos.CreateUserRequest;
import com.flipkart.freshtrack.dto.UserDtos.UserResponse;
import com.flipkart.freshtrack.entity.Role;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.entity.UserWarehouseMapping;
import com.flipkart.freshtrack.entity.Warehouse;
import com.flipkart.freshtrack.exception.BadRequestException;
import com.flipkart.freshtrack.exception.NotFoundException;
import com.flipkart.freshtrack.repository.UserRepository;
import com.flipkart.freshtrack.repository.UserWarehouseMappingRepository;
import com.flipkart.freshtrack.repository.WarehouseRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {
    private final UserRepository userRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserWarehouseMappingRepository mappingRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(UserRepository userRepository,
                            WarehouseRepository warehouseRepository,
                            UserWarehouseMappingRepository mappingRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.warehouseRepository = warehouseRepository;
        this.mappingRepository = mappingRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(user -> Mapper.toUserResponse(user, mappingRepository.findByUserId(user.getId())))
                .toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("Email already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        UserEntity saved = userRepository.save(user);
        if (request.role() == Role.HUB_USER && request.warehouseIds() != null && !request.warehouseIds().isEmpty()) {
            replaceMappings(saved, request.warehouseIds());
        }
        return Mapper.toUserResponse(saved, mappingRepository.findByUserId(saved.getId()));
    }

    @Transactional
    public UserResponse assignWarehouses(Long userId, AssignWarehousesRequest request) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
        replaceMappings(user, request.warehouseIds());
        return Mapper.toUserResponse(user, mappingRepository.findByUserId(user.getId()));
    }

    private void replaceMappings(UserEntity user, List<String> warehouseIds) {
        mappingRepository.deleteByUserId(user.getId());
        for (String warehouseId : warehouseIds.stream().distinct().toList()) {
            Warehouse warehouse = warehouseRepository.findById(warehouseId)
                    .orElseThrow(() -> new NotFoundException("Warehouse_ID does not exist: " + warehouseId));
            UserWarehouseMapping mapping = new UserWarehouseMapping();
            mapping.setUser(user);
            mapping.setWarehouse(warehouse);
            mappingRepository.save(mapping);
        }
    }
}
