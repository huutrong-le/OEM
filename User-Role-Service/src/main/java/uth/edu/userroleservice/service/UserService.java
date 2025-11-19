package uth.edu.userroleservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uth.edu.userroleservice.dto.AdminCreateUserRequest;
import uth.edu.userroleservice.model.Role;
import uth.edu.userroleservice.model.User;
import uth.edu.userroleservice.repository.RoleRepository;
import uth.edu.userroleservice.repository.UserRepository;
import uth.edu.userroleservice.dto.UpdateUserRequest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Phương thức mới của bạn: Admin tạo User với các vai trò
     */
    @Transactional
    public User createUserWithRoles(AdminCreateUserRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Mã hóa mật khẩu

        Set<Role> assignedRoles = new HashSet<>();

        // Kiểm tra xem admin có gửi vai trò nào không
        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            // Nếu không, gán vai trò mặc định (ví dụ)
            Role defaultRole = roleRepository.findByName("ROLE_SC_TECHNICIAN")
                    .orElseThrow(() -> new RuntimeException("Error: Default role not found."));
            assignedRoles.add(defaultRole);
        } else {
            // Nếu có, lặp qua và gán các vai trò được yêu cầu
            for (String roleName : request.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Error: Role '" + roleName + "' not found."));
                assignedRoles.add(role);
            }
        }

        user.setRoles(assignedRoles);
        return userRepository.save(user);
    }

    /**
     * Lấy tất cả người dùng
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Gán một vai trò cho người dùng
     */
    @Transactional
    public User assignRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Error: Role '" + roleName + "' not found."));

        user.getRoles().add(role); // Thêm vai trò mới
        return userRepository.save(user);
    }

    /**
     * Xóa một vai trò khỏi người dùng
     */
    @Transactional
    public User removeRoleFromUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Error: Role '" + roleName + "' not found."));

        user.getRoles().remove(role); // Xóa vai trò
        return userRepository.save(user);
    }

    /**
     * API để Admin Bật/Tắt (toggle) trạng thái 'enabled' của user
     */
    @Transactional
    public User toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        // Lật ngược trạng thái: true -> false, false -> true
        user.setEnabled(!user.isEnabled());

        return userRepository.save(user);
    }

    /**
     * API để Admin cập nhật thông tin (email, roles) của user
     */
    @Transactional
    public User updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        // Cập nhật Email (nếu có)
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            // Kiểm tra xem email mới đã được ai dùng chưa
            if (!request.getEmail().equals(user.getEmail()) &&
                    userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            user.setEmail(request.getEmail());
        }

        // Cập nhật Roles (nếu có)
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            Set<Role> assignedRoles = new HashSet<>();
            for (String roleName : request.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Error: Role '" + roleName + "' not found."));
                assignedRoles.add(role);
            }
            user.setRoles(assignedRoles); // Ghi đè bộ vai trò cũ
        }

        return userRepository.save(user);
    }
}