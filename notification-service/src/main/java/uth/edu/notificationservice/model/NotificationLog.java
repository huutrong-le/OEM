package uth.edu.notificationservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class NotificationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recipient; // (Email, SĐT, v.v.)
    private String subject;
    @Lob // (Dùng @Lob cho nội dung dài)
    private String body;
    private String status; // (Vd: "SENT", "FAILED")
    private LocalDateTime sentAt;
}
