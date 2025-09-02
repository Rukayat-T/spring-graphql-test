package com.example.AuthService.controller;

import com.example.AuthService.config.JwtConfig;
import com.example.AuthService.dto.LoginRequest;
import com.example.AuthService.entity.Permission;
import com.example.AuthService.entity.User;
import com.example.AuthService.repository.PermissionRepository;
import com.example.AuthService.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtConfig.generateToken(user);
        return ResponseEntity.ok(token);
    }

    @Transactional
    @PostMapping("/createAdmin")
    public ResponseEntity<String> createAdmin(@RequestBody LoginRequest request) {
        System.out.println(request);
        Set<Permission> userPermissions = new HashSet<>();

        Permission adminPermission = permissionRepository.findByName("ADMIN")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name("ADMIN")
                                .description("user is an admin")
                                .build()));
        userPermissions.add(adminPermission);

        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .permissions(userPermissions)
                .build());

        return this.login(request);
    }


}
