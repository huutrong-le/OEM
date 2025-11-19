package uth.edu.userroleservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PutMapping;
import uth.edu.userroleservice.dto.AdminCreateUserRequest;
import uth.edu.userroleservice.model.User;
import uth.edu.userroleservice.service.UserService;
import uth.edu.userroleservice.dto.UpdateUserRequest;

import java.util.List;

@RestController
@RequestMapping("/api/users") // <-- Đường dẫn MỚI, bảo mật
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * API để Admin tạo một user mới với các vai trò tùy chọn.
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<?> adminCreateUser(@RequestBody AdminCreateUserRequest request) {
        try {
            User newUser = userService.createUserWithRoles(request);
            return ResponseEntity.ok(newUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * API để Admin lấy danh sách tất cả user.
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * API để Admin gán vai trò cho user
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @PostMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<?> assignRoleToUser(@PathVariable Long userId, @PathVariable String roleName) {
        try {
            User updatedUser = userService.assignRoleToUser(userId, roleName);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * API để Admin Bật/Tắt (toggle) trạng thái 'enabled'
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @PutMapping("/{userId}/toggle-status") // <-- API MỚI
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long userId) {
        try {
            User updatedUser = userService.toggleUserStatus(userId);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * API để Admin cập nhật (Edit) thông tin user
     * Chỉ những ai có quyền 'MANAGE_USERS' mới được gọi.
     */
    @PutMapping("/{userId}") // <-- API MỚI
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<?> updateUser(
            @PathVariable Long userId,
            @RequestBody UpdateUserRequest request
    ) {
        try {
            User updatedUser = userService.updateUser(userId, request);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}