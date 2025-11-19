package uth.edu.userroleservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import uth.edu.userroleservice.dto.LoginRequest;
import uth.edu.userroleservice.dto.RegisterRequest;
import uth.edu.userroleservice.dto.JwtAuthenticationResponse;
import uth.edu.userroleservice.security.JwtTokenProvider;
import uth.edu.userroleservice.model.User;
import uth.edu.userroleservice.repository.UserRepository;
import uth.edu.userroleservice.repository.RoleRepository;
import uth.edu.userroleservice.model.Role;

import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ... (inject RoleRepository nếu cần)
    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        // Spring Security thực hiện xác thực
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // Nếu xác thực thành công, set vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Tạo JWT token
        String jwt = tokenProvider.generateToken(authentication);

        // Trả về token cho client
        return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));
    }

    @PostMapping("/register")
    @Transactional // Thêm @Transactional để đảm bảo lưu cả User và Role (nếu cần)
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        if (userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Username is already taken!");
        }

        // Tạo user mới
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword())); // MÃ HÓA MẬT KHẨU

        // --- PHẦN HOÀN THIỆN ---
        // Tìm Role mặc định (ví dụ: SC_TECHNICIAN) trong DB
        String defaultRoleName = "ROLE_SC_TECHNICIAN"; // Hoặc "ROLE_ADMIN", "ROLE_EVM_STAFF" tùy bạn
        Role userRole = roleRepository.findByName(defaultRoleName)
                .orElseThrow(() -> new RuntimeException("Error: Role '" + defaultRoleName + "' is not found."));

        // Gán role đó cho user
        user.setRoles(Collections.singleton(userRole));
        // -----------------------

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }
}
