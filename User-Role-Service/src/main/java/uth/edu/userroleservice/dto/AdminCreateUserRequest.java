package uth.edu.userroleservice.dto;

import lombok.Data;
import java.util.Set;

@Data
public class AdminCreateUserRequest {
    private String username;
    private String email;
    private String password;
    private Set<String> roles; // <-- Khác biệt: Admin có thể gửi tên các vai trò
}