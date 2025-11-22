package uth.edu.userroleservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uth.edu.userroleservice.model.Role;
import uth.edu.userroleservice.repository.RoleRepository;
import java.util.List;

@RestController
@RequestMapping("/api/roles") // <-- Đường dẫn MỚI
public class RoleController {

    @Autowired
    private RoleRepository roleRepository; // Chúng ta chỉ cần Repository

    /**
     * API để Admin lấy danh sách tất cả các vai trò.
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<List<Role>> getAllRoles() {
        // Chỉ cần dùng hàm có sẵn của JpaRepository
        List<Role> roles = roleRepository.findAll();
        return ResponseEntity.ok(roles);
    }

    /**
     * API PUBLIC để lấy danh sách roles cho form đăng ký/tạo user.
     * Không yêu cầu authentication.
     */
    @GetMapping("/public")
    public ResponseEntity<List<Role>> getPublicRoles() {
        List<Role> roles = roleRepository.findAll();
        return ResponseEntity.ok(roles);
    }
}