package uth.edu.userroleservice.dto;

import lombok.Data;
import java.util.Set;

@Data
public class UpdateUserRequest {
    // Chúng ta chỉ cho phép Admin sửa email và vai trò
    // (Không nên sửa username, và password nên là một chức năng "Reset" riêng)
    private String email;
    private Set<String> roles;
}