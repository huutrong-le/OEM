package uth.edu.userroleservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permissions")
@Getter
@Setter
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String name; // Ví dụ: "CREATE_WARRANTY_CLAIM", "APPROVE_WARRANTY_CLAIM"
}